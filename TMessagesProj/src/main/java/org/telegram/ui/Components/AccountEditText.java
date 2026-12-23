package org.telegram.ui.Components;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import androidx.core.view.inputmethod.EditorInfoCompat;

import org.telegram.messenger.UserConfig;
import org.telegram.messenger.forkgram.HiddenAccountHelper;

public class AccountEditText extends EditText {
    public AccountEditText(Context context) {
        super(context);
    }

    protected AccountEditText(Context context, int style) {
        super(context, null, 0, style);
    }

    // Only modify this connection. The same view may later serve a visible account.
    public static void applyKeyboardPrivacy(EditorInfo info) {
        if (HiddenAccountHelper.getIncognitoKeyboard() && HiddenAccountHelper.isAccountHidden(UserConfig.selectedAccount)) {
            info.imeOptions |= EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING;
        }
    }

    @Override
    public InputConnection onCreateInputConnection(EditorInfo info) {
        InputConnection connection = super.onCreateInputConnection(info);
        applyKeyboardPrivacy(info);
        return connection;
    }
}
