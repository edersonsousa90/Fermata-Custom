package me.aap.fermata.addon.web.yt;

import android.webkit.WebResourceRequest;
import android.webkit.WebView;

import androidx.annotation.NonNull;

import me.aap.fermata.addon.web.FermataWebClient;
import me.aap.fermata.addon.web.WebBrowserFragment;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.utils.log.Log;

/**
 * @author Andrey Pavlenko
 */
public class YoutubeWebClient extends FermataWebClient {

	private android.view.View retryPanel;

	void setRetryPanel(android.view.View panel) {
		retryPanel = panel;
	}

	@Override
	public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
		if (retryPanel != null) retryPanel.setVisibility(android.view.View.GONE);
		super.onPageStarted(view, url, favicon);
	}

	@Override
	public void onReceivedError(@NonNull WebView view, @NonNull WebResourceRequest request,
			@NonNull androidx.webkit.WebResourceErrorCompat error) {
		super.onReceivedError(view, request, error);
		if (request.isForMainFrame()) showRetry(view);
	}

	@Override
	public void onReceivedHttpError(WebView view, WebResourceRequest request,
			android.webkit.WebResourceResponse response) {
		super.onReceivedHttpError(view, request, response);
		if (request.isForMainFrame() && response.getStatusCode() >= 500) showRetry(view);
	}

	private void showRetry(WebView view) {
		if (retryPanel == null || !retryPanel.isAttachedToWindow()) return;
		retryPanel.setVisibility(android.view.View.VISIBLE);
		MainActivityDelegate.getActivityDelegate(view.getContext()).onSuccess(
				a -> a.setContentLoading(me.aap.utils.async.Completed.completedVoid()));
	}

	@Override
	public boolean shouldOverrideUrlLoading(@NonNull WebView view, @NonNull WebResourceRequest request) {
		if (!isYoutubeUri(request.getUrl())) {
			MainActivityDelegate a = MainActivityDelegate.get(view.getContext());

			try {
				if (!(a.showFragment(
						me.aap.fermata.R.id.web_browser_fragment) instanceof WebBrowserFragment f))
					return false;
				f.loadUrl(request.getUrl().toString());
				return true;
			} catch (IllegalArgumentException ex) {
				Log.d(ex);
			}
		}

		return false;
	}
}
