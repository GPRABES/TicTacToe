package np.com.prabeshghimire.apps.tictactoe;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Toast;

public class InfoActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private WebView webview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);

        String toolbarTitile = "TicTacToe";
        String contentUrl = "file:///android_asset/privacy.html";

        Intent intent = getIntent();
        String info = intent.getStringExtra("info");

        if (info != null && info.equals("privacy.html")) {
            toolbarTitile = " Privacy Policy";
        } else if (info != null && info.equals("terms.html")) {
            toolbarTitile = " Terms of Service";
        } else if (info != null && info.equals("credits.html")) {
            toolbarTitile = " Credits";
        }

        toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.ic_tic_tac_toe);
        toolbar.setTitle(toolbarTitile);
        setSupportActionBar(toolbar);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(InfoActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
            }
        });

        webview = findViewById(R.id.webview);
        webview.loadUrl("file:///android_asset/" + info);

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        overridePendingTransition(0, 0);
    }
}
