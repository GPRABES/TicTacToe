package np.com.prabeshghimire.apps.tictactoe;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.bottomsheet.BottomSheetBehavior;


public class MainActivity extends AppCompatActivity implements View.OnClickListener, View.OnLongClickListener {

    public static final String TAG = "MainActivity";
    public static final int RC_SIGN_IN = 7000;
    private Toolbar toolbar;
    private RelativeLayout humanVsHuman;
    private RelativeLayout humanVsComputer;
    private boolean doubleBackToExitPressedOnce = false;
    private RelativeLayout bottomSheet;
    private BottomSheetBehavior bottomSheetBehavior;
    private SharedPreferences sharedPreferences;
    private ImageView player1ImgWithFriend;
    private ImageView player2ImgWithFriend;
    private ImageView player1ImgWithBot;
    private ImageView player2ImgWithBot;

    private ImageView boy1Img;
    private ImageView boy2Img;
    private ImageView boy3Img;
    private ImageView boy4Img;
    private ImageView girl1Img;
    private ImageView girl2Img;
    private ImageView girl3Img;
    private ImageView girl4Img;

    private View tealColor;
    private View indigoColor;
    private View orangeColor;
    private View lightgreenColor;
    private View pinkColor;
    private View purpleColor;
    private View bluegreyColor;
    private View blueColor;

    private TextView privacyPolicy;
    private TextView termsOfService;
    private TextView credits;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.SplashTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getApplicationContext().getSharedPreferences("settings", MODE_PRIVATE);

//      signInSilently();

//      taking care of various ads
        adsManager();

//      setting toolbar
        toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.ic_tic_tac_toe);
        toolbar.setTitle(R.string.app_name);
        setSupportActionBar(toolbar);

//      initializing UI components
        humanVsComputer = findViewById(R.id.human_versus_computer);
        humanVsHuman = findViewById(R.id.human_versus_human);
        bottomSheet = findViewById(R.id.bottom_sheet);
        player1ImgWithFriend = findViewById(R.id.player_1_img_with_friend);
        player2ImgWithFriend = findViewById(R.id.player_2_img_with_friend);
        player1ImgWithBot = findViewById(R.id.player_1_img_with_bot);
        player2ImgWithBot = findViewById(R.id.player_2_img_with_bot);


        player1ImgWithFriend.setImageResource(sharedPreferences.getInt("player_1_img_with_friend", R.drawable.ic_boy_3));
        player2ImgWithFriend.setImageResource(sharedPreferences.getInt("player_2_img_with_friend", R.drawable.ic_girl_2));
        player1ImgWithBot.setImageResource(sharedPreferences.getInt("player_1_img_with_bot", R.drawable.ic_boy_3));
        player2ImgWithBot.setImageResource(sharedPreferences.getInt("player_2_img_with_bot", R.drawable.ic_computer));


//      init the bottomsheet behavior
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);

        boy1Img = findViewById(R.id.boy_1);
        boy2Img = findViewById(R.id.boy_2);
        boy3Img = findViewById(R.id.boy_3);
        boy4Img = findViewById(R.id.boy_4);
        girl1Img = findViewById(R.id.girl_1);
        girl2Img = findViewById(R.id.girl_2);
        girl3Img = findViewById(R.id.girl_3);
        girl4Img = findViewById(R.id.girl_4);

        tealColor = findViewById(R.id.teal);
        orangeColor = findViewById(R.id.orange);
        pinkColor = findViewById(R.id.pink);
        purpleColor = findViewById(R.id.purple);
        lightgreenColor = findViewById(R.id.lightgreen);
        indigoColor = findViewById(R.id.indigo);
        blueColor = findViewById(R.id.blue);
        bluegreyColor = findViewById(R.id.bluegrey);

        privacyPolicy = findViewById(R.id.privacy_policy);
        termsOfService = findViewById(R.id.terms_of_service);
        credits = findViewById(R.id.credits);

        privacyPolicy.setOnClickListener(this);
        termsOfService.setOnClickListener(this);
        credits.setOnClickListener(this);


        humanVsComputer.setOnClickListener(this);
        humanVsHuman.setOnClickListener(this);

        boy1Img.setOnClickListener(this);
        boy2Img.setOnClickListener(this);
        boy3Img.setOnClickListener(this);
        boy4Img.setOnClickListener(this);
        girl1Img.setOnClickListener(this);
        girl2Img.setOnClickListener(this);
        girl3Img.setOnClickListener(this);
        girl4Img.setOnClickListener(this);

        boy1Img.setOnLongClickListener(this);
        boy2Img.setOnLongClickListener(this);
        boy3Img.setOnLongClickListener(this);
        boy4Img.setOnLongClickListener(this);
        girl1Img.setOnLongClickListener(this);
        girl2Img.setOnLongClickListener(this);
        girl3Img.setOnLongClickListener(this);
        girl4Img.setOnLongClickListener(this);

        tealColor.setOnClickListener(this);
        lightgreenColor.setOnClickListener(this);
        orangeColor.setOnClickListener(this);
        indigoColor.setOnClickListener(this);
        bluegreyColor.setOnClickListener(this);
        blueColor.setOnClickListener(this);
        pinkColor.setOnClickListener(this);
        purpleColor.setOnClickListener(this);

        tealColor.setOnLongClickListener(this);
        lightgreenColor.setOnLongClickListener(this);
        orangeColor.setOnLongClickListener(this);
        indigoColor.setOnLongClickListener(this);
        bluegreyColor.setOnLongClickListener(this);
        blueColor.setOnLongClickListener(this);
        pinkColor.setOnLongClickListener(this);
        purpleColor.setOnLongClickListener(this);
//        googleSignIn.setOnClickListener(this);


    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sharedPreferences.getBoolean("initial_attempt", true)) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("initial_attempt", false);
            editor.putInt("player_1_img_with_friend", R.drawable.ic_boy_3);
            editor.putInt("player_1_img_with_bot", R.drawable.ic_boy_3);
            editor.putInt("player_2_img_with_friend", R.drawable.ic_girl_2);
            editor.putInt("player_2_img_with_bot", R.drawable.ic_computer);
            editor.apply();
            Toast.makeText(this, "first attempt in app", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.setting:
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.human_versus_computer: {
                startActivity(new Intent(MainActivity.this, ComputerActivity.class));
                overridePendingTransition(0, 0);
                break;
            }
            case R.id.human_versus_human: {
                startActivity(new Intent(MainActivity.this, FriendActivity.class));
                overridePendingTransition(0, 0);
                break;
            }

            case R.id.boy_1: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_boy_1).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_boy_1).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_boy_1);
                player1ImgWithBot.setImageResource(R.drawable.ic_boy_1);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.boy_2: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_boy_2).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_boy_2).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_boy_2);
                player1ImgWithBot.setImageResource(R.drawable.ic_boy_2);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.boy_3: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_boy_3).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_boy_3).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_boy_3);
                player1ImgWithBot.setImageResource(R.drawable.ic_boy_3);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.boy_4: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_boy_4).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_boy_4).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_boy_4);
                player1ImgWithBot.setImageResource(R.drawable.ic_boy_4);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_1: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_girl_1).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_girl_1).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_girl_1);
                player1ImgWithBot.setImageResource(R.drawable.ic_girl_1);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_2: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_girl_2).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_girl_2).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_girl_2);
                player1ImgWithBot.setImageResource(R.drawable.ic_girl_2);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_3: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_girl_3).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_girl_3).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_girl_3);
                player1ImgWithBot.setImageResource(R.drawable.ic_girl_3);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_4: {
                sharedPreferences.edit().putInt("player_1_img_with_friend", R.drawable.ic_girl_4).apply();
                sharedPreferences.edit().putInt("player_1_img_with_bot", R.drawable.ic_girl_4).apply();
                player1ImgWithFriend.setImageResource(R.drawable.ic_girl_4);
                player1ImgWithBot.setImageResource(R.drawable.ic_girl_4);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.teal: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_teal).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.teal).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.lightgreen: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_lightgreen).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.lightgreen).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.orange: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_orange).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.orange).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.purple: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_purple).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.purple).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.pink: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_pink).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.pink).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.blue: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_blue).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.blue).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.bluegrey: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_bluegrey).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.bluegrey).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.indigo: {
                sharedPreferences.edit().putInt("player_1_flag", R.drawable.circle_indigo).apply();
                sharedPreferences.edit().putInt("player_1_score_background", R.color.indigo).apply();
                Toast.makeText(getApplicationContext(), "flag color is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.privacy_policy: {
                Intent intent =  new Intent(this, InfoActivity.class);
                intent.putExtra("info", "privacy.html");
                startActivity(intent);
                overridePendingTransition(0, 0);
                break;
            }
            case R.id.terms_of_service: {
                Intent intent =  new Intent(this, InfoActivity.class);
                intent.putExtra("info", "terms.html");
                startActivity(intent);
                overridePendingTransition(0, 0);
                break;
            }
            case R.id.credits: {
                Intent intent =  new Intent(this, InfoActivity.class);
                intent.putExtra("info", "credits.html");
                startActivity(intent);
                overridePendingTransition(0, 0);
                break;
            }

        }
    }

    @Override
    public boolean onLongClick(View v) {

        switch (v.getId()) {
            case R.id.boy_1: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_boy_1).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_boy_1);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.boy_2: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_boy_2).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_boy_2);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.boy_3: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_boy_3).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_boy_3);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.boy_4: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_boy_4).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_boy_4);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_1: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_girl_1).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_girl_1);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_2: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_girl_2).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_girl_2);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_3: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_girl_3).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_girl_3);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.girl_4: {
                sharedPreferences.edit().putInt("player_2_img_with_friend", R.drawable.ic_girl_4).apply();
                player2ImgWithFriend.setImageResource(R.drawable.ic_girl_4);
                Toast.makeText(getApplicationContext(), "player avatar is set", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.teal: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_teal).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.teal).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.lightgreen: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_lightgreen).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.lightgreen).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.orange: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_orange).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.orange).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.purple: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_purple).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.purple).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.pink: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_pink).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.pink).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.blue: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_blue).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.blue).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.bluegrey: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_bluegrey).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.bluegrey).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
            case R.id.indigo: {
                sharedPreferences.edit().putInt("player_2_flag", R.drawable.cross_indigo).apply();
                sharedPreferences.edit().putInt("player_2_score_background", R.color.indigo).apply();
                Toast.makeText(getApplicationContext(), "flag color is set for p2", Toast.LENGTH_SHORT).show();
                break;
            }
        }
        return true;
    }

    private void adsManager() {
        MobileAds.initialize(this, getString(R.string.app_id));

        AdView adView = new AdView(this);
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId(getString(R.string.banner_main_activity_ad_unit_id));
        // TODO: Add adView to your view hierarchy.
        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            return;
        }

        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, "Please click BACK again to exit", Toast.LENGTH_SHORT).show();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                doubleBackToExitPressedOnce = false;
            }
        }, 2000);
    }
}
