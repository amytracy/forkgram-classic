package org.telegram.ui.ActionBar;

import android.app.Dialog;
import android.content.Context;
import android.view.WindowManager;

import org.telegram.messenger.UserConfig;
import org.telegram.messenger.forkgram.HiddenAccountHelper;

/** A dialog has its own window, independent of the activity's capture restrictions. */
public class AccountDialog extends Dialog {
    private boolean addedSecureFlag;

    public AccountDialog(Context context) {
        super(context);
    }

    public AccountDialog(Context context, int theme) {
        super(context, theme);
    }

    @Override
    protected void onStart() {
        super.onStart();
        int secure = WindowManager.LayoutParams.FLAG_SECURE;
        if (HiddenAccountHelper.shouldBlockScreenshots(UserConfig.selectedAccount)) {
            if ((getWindow().getAttributes().flags & secure) == 0) {
                getWindow().addFlags(secure);
                addedSecureFlag = true;
            }
        } else if (addedSecureFlag) {
            getWindow().clearFlags(secure);
            addedSecureFlag = false;
        }
    }
}
