package com.hesta.gtasa;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int REQUEST_GAME_FOLDER = 4101;
    private static final String PREFS = "game_data_access";
    private static final String KEY_TREE_URI = "tree_uri";

    private TextView engineStatus;
    private TextView folderStatus;

    private static native String nativeBootstrapStatus();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        refreshStatus();
    }

    private void buildScreen() {
        int pad = dp(20);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, pad, pad, pad);
        content.setBackgroundColor(0xFF101827);

        TextView title = new TextView(this);
        title.setText("GTA San Andreas: PC Android");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));

        TextView subtitle = new TextView(this);
        subtitle.setText("ARM64 · Android 10+ · Development build");
        subtitle.setTextColor(0xFF9CA3AF);
        subtitle.setTextSize(13);
        content.addView(subtitle);

        addSection(content, "Native engine");
        engineStatus = addBody(content, "Checking native library…");

        addSection(content, "Game data folder");
        folderStatus = addBody(content, "No folder selected.");

        Button chooseFolder = new Button(this);
        chooseFolder.setText("SELECT GAME DATA FOLDER");
        chooseFolder.setOnClickListener(v -> openFolderPicker());
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        buttonParams.topMargin = dp(20);
        content.addView(chooseFolder, buttonParams);

        TextView note = addBody(content,
                "This is the Android application shell. The GTA SA PC engine, " +
                "game-data validator, archive loader and renderer are not integrated yet. " +
                "Selecting a folder stores Android's read/write permission; it does not " +
                "mean the game has loaded.");
        note.setTextColor(0xFFFFD18A);
        note.setPadding(0, dp(22), 0, 0);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        setContentView(scroll);
    }

    private void addSection(LinearLayout parent, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(0xFF60A5FA);
        label.setTextSize(16);
        label.setPadding(0, dp(26), 0, dp(8));
        parent.addView(label);
    }

    private TextView addBody(LinearLayout parent, String text) {
        TextView body = new TextView(this);
        body.setText(text);
        body.setTextColor(0xFFE5E7EB);
        body.setTextSize(14);
        body.setLineSpacing(dp(3), 1.0f);
        parent.addView(body);
        return body;
    }

    private void openFolderPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_GAME_FOLDER);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_GAME_FOLDER || resultCode != RESULT_OK
                || data == null || data.getData() == null) {
            return;
        }

        Uri treeUri = data.getData();
        int granted = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            getContentResolver().takePersistableUriPermission(treeUri, granted);
            getPreferences(MODE_PRIVATE).edit()
                    .putString(KEY_TREE_URI, treeUri.toString())
                    .apply();
            refreshStatus();
        } catch (SecurityException exception) {
            folderStatus.setText("Android did not grant persistent access. Select the folder again.");
        }
    }

    private void refreshStatus() {
        try {
            engineStatus.setText(nativeBootstrapStatus());
        } catch (UnsatisfiedLinkError error) {
            engineStatus.setText("Native library failed to load: " + error.getMessage());
        }

        String stored = getPreferences(MODE_PRIVATE).getString(KEY_TREE_URI, null);
        if (stored == null) {
            folderStatus.setText("No folder selected. Choose the folder containing the PC game data.");
            return;
        }

        Uri treeUri = Uri.parse(stored);
        boolean permissionHeld = false;
        for (android.content.UriPermission permission :
                getContentResolver().getPersistedUriPermissions()) {
            if (treeUri.equals(permission.getUri()) && permission.isReadPermission()) {
                permissionHeld = true;
                break;
            }
        }

        if (!permissionHeld) {
            folderStatus.setText("Saved folder access has expired. Select the folder again.");
            return;
        }

        String displayName = DocumentsContract.getTreeDocumentId(treeUri);
        folderStatus.setText("Folder access saved. Document ID: " + displayName
                + "\nThe game-data manifest has not yet been implemented.");
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
