package com.hesta.gtasa;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int REQUEST_GAME_FOLDER = 4101;
    private static final String KEY_TREE_URI = "tree_uri";

    private TextView engineStatus;
    private TextView folderStatus;
    private GameSurfaceView gameSurface;

    static {
        System.loadLibrary("gtasa_port");
    }

    private static native String nativeBootstrapStatus();
    static native void nativeOnSurfaceCreated();
    static native void nativeOnSurfaceChanged(int width, int height);
    static native void nativeOnDrawFrame();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        refreshStatus();
    }

    private void buildScreen() {
        int pad = dp(16);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF101827);

        TextView title = new TextView(this);
        title.setText("GTA San Andreas: PC Android");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        engineStatus = addBody(root, "Loading native runtime…");
        folderStatus = addBody(root, "No game-data folder selected.");

        Button chooseFolder = new Button(this);
        chooseFolder.setText("SELECT GAME DATA FOLDER");
        chooseFolder.setOnClickListener(v -> openFolderPicker());
        root.addView(chooseFolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        gameSurface = new GameSurfaceView(this);
        LinearLayout.LayoutParams surfaceParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        surfaceParams.topMargin = dp(10);
        surfaceParams.bottomMargin = dp(10);
        root.addView(gameSurface, surfaceParams);

        TextView note = addBody(root,
                "OpenGL ES 3 diagnostic surface only. The GTA SA engine, game-data " +
                "validation, archive loading and game renderer are not integrated yet.");
        note.setTextColor(0xFFFFD18A);
        setContentView(root);
    }

    private TextView addBody(LinearLayout parent, String text) {
        TextView body = new TextView(this);
        body.setText(text);
        body.setTextColor(0xFFE5E7EB);
        body.setTextSize(12);
        body.setPadding(0, dp(4), 0, dp(4));
        parent.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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
            refreshFolderStatus();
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
        refreshFolderStatus();
    }

    private void refreshFolderStatus() {
        String stored = getPreferences(MODE_PRIVATE).getString(KEY_TREE_URI, null);
        if (stored == null) {
            folderStatus.setText("No game-data folder selected.");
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
            folderStatus.setText("Saved folder access expired. Select the folder again.");
            return;
        }

        String documentId;
        try {
            documentId = DocumentsContract.getTreeDocumentId(treeUri);
        } catch (IllegalArgumentException exception) {
            documentId = treeUri.getLastPathSegment();
        }
        folderStatus.setText("Folder permission saved: " + documentId
                + " (game files have not been validated).");
    }

    @Override
    protected void onPause() {
        if (gameSurface != null) {
            gameSurface.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameSurface != null) {
            gameSurface.onResume();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
