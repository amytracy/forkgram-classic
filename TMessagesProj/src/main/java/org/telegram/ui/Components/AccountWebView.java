package org.telegram.ui.Components;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.webkit.WebView;

public class AccountWebView extends WebView {
    public AccountWebView(Context context) {
        super(context);
    }

    @Override
    public InputConnection onCreateInputConnection(EditorInfo info) {
        InputConnection connection = super.onCreateInputConnection(info);
        AccountEditText.applyKeyboardPrivacy(info);
        return connection;
    }
}
