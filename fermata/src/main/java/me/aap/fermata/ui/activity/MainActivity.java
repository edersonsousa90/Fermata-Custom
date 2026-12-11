package me.aap.fermata.ui.activity;

import static android.media.AudioManager.ADJUST_LOWER;
import static android.media.AudioManager.ADJUST_RAISE;
import static android.media.AudioManager.FLAG_SHOW_UI;
import static android.media.AudioManager.STREAM_MUSIC;
import static android.os.Build.VERSION.SDK_INT;
import static android.view.InputDevice.SOURCE_CLASS_POINTER;
import static android.view.MotionEvent.ACTION_SCROLL;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.MINUTES;
import static me.aap.fermata.util.Utils.createDownloader;
import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.async.Completed.completedNull;
import static me.aap.utils.async.Completed.completedVoid;
import static me.aap.utils.async.Completed.failed;
import static me.aap.utils.pref.PreferenceStore.Pref.sa;
import static me.aap.utils.ui.UiUtils.showAlert;

import android.content.Context;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.FileProvider;

import com.google.android.play.core.splitcompat.SplitCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.aap.fermata.BuildConfig;
import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.addon.AddonInfo;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.media.service.FermataMediaServiceConnection;
import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.collection.NaturalOrderComparator;
import me.aap.utils.function.Supplier;
import me.aap.utils.log.Log;
import me.aap.utils.net.http.HttpConnection;
import me.aap.utils.net.http.HttpFileDownloader;
import me.aap.utils.pref.PreferenceStore;
import me.aap.utils.pref.PreferenceStore.Pref;
import me.aap.utils.text.TextUtils;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.activity.AppActivity;
import me.aap.utils.ui.activity.SplitCompatActivityBase;

public class MainActivity extends SplitCompatActivityBase
		implements FermataActivity, AddonManager.Listener {
	private static FermataMediaServiceConnection service;
	private static MainActivity activeInstance;
	private int nightMode;

	@Nullable
	public static MainActivity getActiveInstance() {
		return activeInstance;
	}

	@Override
	protected FutureSupplier<MainActivityDelegate> createDelegate(AppActivity a) {
		FermataMediaServiceConnection s = service;

		if ((s != null) && s.isConnected()) {
			return completed(new MainActivityDelegate(a, service.createBinder()));
		}

		return FermataMediaServiceConnection.connect(a).map(c -> {
			assert service == null;
			service = c;
			return new MainActivityDelegate(a, service.createBinder());
		}).onFailure(err -> showAlert(getContext(), String.valueOf(err)));
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(MainActivityDelegate.attachBaseContext(base));
	}

	@Override
	public void finish() {
		FermataMediaServiceConnection s = service;
		service = null;
		if (s != null) s.disconnect();
		super.finish();
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
		MainActivityDelegate.setTheme(this,
				isCarActivity() || FermataApplication.get().isMirroringMode());
		AddonManager.get().addBroadcastListener(this);
		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override
			public void handleOnBackPressed() {
				getActivityDelegate().onSuccess(MainActivityDelegate::onBackPressed);
			}
		});
		super.onCreate(savedInstanceState);
	}

	@Override
	public void onConfigurationChanged(@NonNull Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		int newNightMode = newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK;
		if (nightMode == newNightMode) return;
		nightMode = newNightMode;

		boolean auto = isCarActivity() || FermataApplication.get().isMirroringMode();
		if (MainActivityPrefs.get().getThemePref(auto) == MainActivityPrefs.THEME_SYSTEM) {
			getActivityDelegate().onSuccess(MainActivityDelegate::recreate);
		}
	}

	@Override
	protected void onDestroy() {
		AddonManager.get().removeBroadcastListener(this);
		super.onDestroy();
	}

	@Override
	protected void onResume() {
		super.onResume();
		activeInstance = this;
		if (BuildConfig.AUTO && !FermataApplication.get().isMirroringMode() &&
				MainActivityPrefs.get().getCheckUpdatesPref()) checkUpdates(false);
	}

	@Override
	protected void onPause() {
		super.onPause();
		activeInstance = null;
	}

	@Override
	public boolean isCarActivity() {
		return false;
	}

	@SuppressWarnings("unchecked")
	@NonNull
	@Override
	public FutureSupplier<MainActivityDelegate> getActivityDelegate() {
		return (FutureSupplier<MainActivityDelegate>) super.getActivityDelegate();
	}

	@Override
	public void onAddonChanged(AddonManager mgr, AddonInfo info, boolean installed) {
		SplitCompat.installActivity(this);
	}

	@Override
	public boolean onGenericMotionEvent(MotionEvent event) {
		if (((event.getSource() & SOURCE_CLASS_POINTER) != 0) && (event.getAction() == ACTION_SCROLL)) {
			AudioManager amgr = (AudioManager) getContext().getSystemService(AUDIO_SERVICE);
			if (amgr == null) return false;
			float v = event.getAxisValue(MotionEvent.AXIS_VSCROLL);
			amgr.adjustStreamVolume(STREAM_MUSIC, (v > 0) ? ADJUST_RAISE : ADJUST_LOWER, FLAG_SHOW_UI);
			return true;
		}

		return super.onGenericMotionEvent(event);
	}

	public FutureSupplier<?> uninstallControl() {
		// The custom build must not request removal of other Fermata packages.
		return completedVoid();
	}

	public void checkUpdates() { checkUpdates(false); }

	public void checkUpdates(boolean manual) {
		if (!BuildConfig.AUTO || FermataApplication.get().isMirroringMode()) return;

		PreferenceStore ps = FermataApplication.get().getPreferenceStore();
		Pref<Supplier<String[]>> deletePref = sa("DELETE_ON_STARTUP", new String[0]);
		String[] delete = ps.getStringArrayPref(deletePref);

		if (delete.length != 0) {
			App.get().getScheduler().schedule(() -> {
				for (String f : delete) {
					try {
						File dir = new File(getCacheDir(), "updates").getCanonicalFile();
						File apk = new File(f).getCanonicalFile();
						if (dir.equals(apk.getParentFile()) && apk.getName().startsWith("Fermata-")
								&& apk.getName().endsWith(".apk")) apk.delete();
					} catch (java.io.IOException ex) {
						Log.e(ex, "Update cache cleanup failed");
					}
				}

				synchronized (this) {
					List<String> l = new ArrayList<>(Arrays.asList(ps.getStringArrayPref(deletePref)));
					l.removeAll(Arrays.asList(delete));
					if (l.isEmpty()) ps.removePref(deletePref);
					else ps.applyStringArrayPref(deletePref, l.toArray(new String[0]));
				}
			}, 1, MINUTES);
		}

		String reqUrl = "https://api.github.com/repos/edersonsousa90/Fermata-Custom/releases/latest";
		HttpConnection.connect(o -> {
			o.url(reqUrl);
			o.userAgent = "Fermata-Custom";
			o.responseTimeout = 30;
		}, (resp, err) -> {
			if (err != null) {
				Log.e(err, "Failed to check updates");
				if (manual) showUpdateMessage("Não foi possível consultar as atualizações. Verifique a conexão.");
				return failed(err);
			}

			resp.getPayload((p, perr) -> {
				if (perr != null) return failed(perr);
				if (resp.getStatusCode() == 404) return completedNull();
				if (resp.getStatusCode() != 200) {
					return failed(new java.io.IOException("GitHub HTTP " + resp.getStatusCode()));
				}

				try {
					JSONObject json = new JSONObject(TextUtils.toString(p, UTF_8));
					String tag = json.getString("tag_name");
					if (!tag.matches("custom-v[0-9]+\\.[0-9]+\\.[0-9]+-r[0-9]+") ||
							json.optBoolean("draft") || json.optBoolean("prerelease")) return completedNull();
					String releaseVersion = tag.substring(8);
					if (NaturalOrderComparator.compareNatural(BuildConfig.VERSION_NAME, releaseVersion) >= 0)
						return completedNull();

					boolean arm64 = java.util.Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a");
					if (!arm64) return failed(new java.io.IOException("Nenhum APK disponível para esta arquitetura."));
					JSONArray assets = json.getJSONArray("assets");
					String expectedUrl = "https://github.com/edersonsousa90/Fermata-Custom/releases/download/"
							+ tag + "/Fermata-Custom-arm64.apk";
					for (int i = 0; i < assets.length(); i++) {
						JSONObject asset = assets.getJSONObject(i);
						if ("Fermata-Custom-arm64.apk".equals(asset.optString("name")) &&
								expectedUrl.equals(asset.optString("browser_download_url"))) {
							return completed(new String[]{tag, expectedUrl, json.optString("body", "")});
						}
					}
					return failed(new java.io.IOException("APK ARM64 ausente no lançamento."));
				} catch (Exception ex) {
					return failed(ex);
				}
			}).main().onSuccess(res -> {
				if (!canShowUpdateMessage()) return;
				if (res == null) {
					if (manual) showAlert(this, "Nenhuma atualização disponível.");
					return;
				}
				UiUtils.showQuestion(getContext(), getString(R.string.update),
						getString(R.string.update_question, res[0]) + (res[2].isEmpty() ? "" : "\n\n" + res[2]),
						AppCompatResources.getDrawable(getContext(), R.drawable.notification))
						.onSuccess(v -> update(res[1], ps, deletePref));
			}).onFailure(failure -> {
				Log.e(failure, "Failed to check updates");
				if (manual) showUpdateMessage("Não foi possível consultar as atualizações. " + failure.getLocalizedMessage());
			});
			return completedVoid();
		});
	}

	private boolean canShowUpdateMessage() {
		return activeInstance == this && !isFinishing() && !FermataApplication.get().isMirroringMode();
	}

	private void showUpdateMessage(String message) {
		App.get().run(() -> {
			if (canShowUpdateMessage()) showAlert(this, message);
		});
	}

	private FutureSupplier<Void> update(String uri, PreferenceStore ps,
																			Pref<Supplier<String[]>> deletePref) {
		if (!BuildConfig.AUTO) return completedVoid();
		try {
			File dir = new File(getCacheDir(), "updates");
			if (!dir.isDirectory() && !dir.mkdirs()) {
				throw new java.io.IOException("Não foi possível criar a pasta de atualização.");
			}
			File tmp = File.createTempFile("Fermata-", ".apk", dir);

			File f = tmp;

			synchronized (this) {
				List<String> l = new ArrayList<>(Arrays.asList(ps.getStringArrayPref(deletePref)));
				l.add(f.getAbsolutePath());
				ps.applyStringArrayPref(deletePref, l.toArray(new String[0]));
			}

			HttpFileDownloader d = createDownloader(getContext(), uri);
			return d.download(uri, f).then(s -> {
				try {
					verifyUpdateApk(f);
				} catch (Exception ex) {
					f.delete();
					Log.e(ex, "Update validation failed");
					App.get().run(() -> showAlert(this, "Atualização recusada: " + ex.getMessage()));
					return failed(ex);
				}
				Uri u = (SDK_INT >= Build.VERSION_CODES.N) ?
						FileProvider.getUriForFile(getApplicationContext(), getPackageName() + ".FileProvider",
								f) : Uri.fromFile(f);

				try {
					installApk(u, true);
				} catch (Exception ex) {
					Log.e(ex, "Update failed");
					App.get().run(() -> showAlert(this, "Update failed: " + ex.getLocalizedMessage()));
					return failed(ex);
				}

				return completedVoid();
			}).onFailure(err -> {
				Log.e(err, "Failed to download apk: ", uri);
				App.get().run(() -> showAlert(this, "Failed to download apk: " + uri));
			});
		} catch (Exception ex) {
			Log.e(ex, "Update failed");
			App.get().run(() -> showAlert(this, "Update failed: " + ex.getLocalizedMessage()));
			return failed(ex);
		}
	}

	@SuppressWarnings("deprecation")
	private void verifyUpdateApk(File file) throws Exception {
		android.content.pm.PackageManager pm = getPackageManager();
		int flags = android.content.pm.PackageManager.GET_SIGNATURES;
		android.content.pm.PackageInfo installed = pm.getPackageInfo(getPackageName(), flags);
		android.content.pm.PackageInfo candidate = pm.getPackageArchiveInfo(file.getAbsolutePath(), flags);
		if (candidate == null || !getPackageName().equals(candidate.packageName)) {
			throw new SecurityException("Pacote incompatível ou APK inválido.");
		}
		if (installed.signatures == null || installed.signatures.length == 0 ||
				candidate.signatures == null || !new java.util.HashSet<>(Arrays.asList(installed.signatures))
				.equals(new java.util.HashSet<>(Arrays.asList(candidate.signatures)))) {
			throw new SecurityException("A assinatura não corresponde à versão instalada.");
		}
		long current = SDK_INT >= 28 ? installed.getLongVersionCode() : installed.versionCode;
		long next = SDK_INT >= 28 ? candidate.getLongVersionCode() : candidate.versionCode;
		if (next <= current) throw new SecurityException("A versão não é mais recente.");
	}
}
