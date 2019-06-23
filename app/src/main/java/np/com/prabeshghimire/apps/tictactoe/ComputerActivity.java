package np.com.prabeshghimire.apps.tictactoe;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class ComputerActivity extends AppCompatActivity implements View.OnClickListener {

    private Toolbar toolbar;
    //ads

    private ImageView box0;
    private ImageView box1;
    private ImageView box2;
    private ImageView box3;
    private ImageView box4;
    private ImageView box5;
    private ImageView box6;
    private ImageView box7;
    private ImageView box8;

    private ImageView playerImg1;
    private ImageView playerImg2;
    private TextView humanScore;
    private TextView botScore;
    private ImageView finishLine;
    private ImageView[] boxList;
    private ImageView tempBox;

    private boolean[] fields;
    private boolean human;
    private boolean bot;

    private Drawable human_flag;
    private Drawable bot_flag;
    private Drawable human_image;
    private Drawable bot_image;

    private int player_score = 0;
    private int bot_score = 0;
    private int[] gameSpace;

    private char[][] gameState;
    private char[] row1, row2, row3, col1, col2, col3, dia1, dia2;
    private boolean[] boxClick;
    private String[] gameStateString;
    private String[] gameWinStateString;

    private ProgressDialog pd;

    private Animation scalePlayerImg;
    private SharedPreferences sharedPreferences;
    private ImageView player1Flag;
    private ImageView player2Flag;

    private int gameWonState;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_computer);

        sharedPreferences = getApplicationContext().getSharedPreferences("settings", MODE_PRIVATE);

        // taking care of ads
        adsManager();

        //initializing UI components
        box0 = findViewById(R.id.box_0);
        box1 = findViewById(R.id.box_1);
        box2 = findViewById(R.id.box_2);
        box3 = findViewById(R.id.box_3);
        box4 = findViewById(R.id.box_4);
        box5 = findViewById(R.id.box_5);
        box6 = findViewById(R.id.box_6);
        box7 = findViewById(R.id.box_7);
        box8 = findViewById(R.id.box_8);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.ic_tic_tac_toe);
        toolbar.setTitle(R.string.app_name);
        setSupportActionBar(toolbar);
        toolbar.getChildAt(0).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ComputerActivity.this, MainActivity.class));
                overridePendingTransition(0,0);
            }
        });


        playerImg1 = findViewById(R.id.player_1_img);
        playerImg2 = findViewById(R.id.player_2_img);
        finishLine = findViewById(R.id.finish_line);
        humanScore = findViewById(R.id.player_1_score);
        botScore = findViewById(R.id.player_2_score);

        player1Flag = findViewById(R.id.player_1_flag);
        player2Flag = findViewById(R.id.player_2_flag);

        human_flag = getResources().getDrawable(sharedPreferences.getInt("player_1_flag", R.drawable.ic_circle));
        bot_flag = getResources().getDrawable(sharedPreferences.getInt("player_2_flag", R.drawable.ic_cross));
        human_image = getResources().getDrawable(sharedPreferences.getInt("player_1_img_with_bot", R.drawable.ic_boy));
        bot_image = getResources().getDrawable(sharedPreferences.getInt("player_2_img_with_bot", R.drawable.ic_computer));


        playerImg1.setImageDrawable(human_image);
        playerImg2.setImageDrawable(bot_image);

        player1Flag.setImageDrawable(getResources().getDrawable(sharedPreferences.getInt("player_1_flag", R.drawable.ic_circle)));
        player2Flag.setImageDrawable(getResources().getDrawable(sharedPreferences.getInt("player_2_flag", R.drawable.ic_cross)));

        Drawable drawable = getResources().getDrawable(R.drawable.score_background_player_1);
        drawable.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.blue)));
        drawable.setAlpha(180);
        humanScore.setBackground(drawable);

        Drawable drawable1 = getResources().getDrawable(R.drawable.score_background_player_2);
        drawable1.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.lightgreen)));
        drawable1.setAlpha(180);
        botScore.setBackground(drawable1);

        // animation stuffs
        scalePlayerImg = AnimationUtils.loadAnimation(this, R.anim.scale_player_img);

        box0.setOnClickListener(this);
        box1.setOnClickListener(this);
        box2.setOnClickListener(this);
        box3.setOnClickListener(this);
        box4.setOnClickListener(this);
        box5.setOnClickListener(this);
        box6.setOnClickListener(this);
        box7.setOnClickListener(this);
        box8.setOnClickListener(this);

        gameWinStateString = new String[2];
        gameWinStateString[0] = "ooo";
        gameWinStateString[1] = "xxx";

        pd = new ProgressDialog(this);

        initGame();


    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.computer_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.reload:
                finishGame(10, false);
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    private void adsManager() {

        MobileAds.initialize(this, getString(R.string.app_id));

        AdView adView = new AdView(this);
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId(getString(R.string.banner_computer_activity_ad_unit_id));
        // TODO: Add adView to your view hierarchy.
        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
    }

    private void updatePlayerImg() {
        if (human) {
            playerImg1.setAnimation(scalePlayerImg);
            playerImg2.setAnimation(null);
        } else {
            playerImg2.setAnimation(scalePlayerImg);
            playerImg1.setAnimation(null);
        }
    }

    private void updatePlayerScore() {
        humanScore.setText(String.valueOf(player_score));
        botScore.setText(String.valueOf(bot_score));
    }

    private void switchPlayer() {
        if (human) {
            human = false;
            bot = true;
        } else {
            human = true;
            bot = false;
        }
        Log.d("SWITCHPLAYER ->human", "" + human);
        Log.d("SWITCHPLAYER ->bot", "" + bot);
    }

    private void initGame() {
        Log.d("INIT", "initGame called ...........................");
        Log.d("INIT -> human", "" + human);
        Log.d("INIT -> bot", "" + bot);

        switchPlayer();
        updatePlayerImg();
        updatePlayerScore();

        tempBox = new ImageView(this);

        gameState = new char[3][3];
        gameSpace = new int[9];

        boxList = new ImageView[9];
        boxList[0] = box0;
        boxList[1] = box1;
        boxList[2] = box2;
        boxList[3] = box3;
        boxList[4] = box4;
        boxList[5] = box5;
        boxList[6] = box6;
        boxList[7] = box7;
        boxList[8] = box8;

        boxClick = new boolean[9];
        boxClick[0] = true;
        boxClick[1] = true;
        boxClick[2] = true;
        boxClick[3] = true;
        boxClick[4] = true;
        boxClick[5] = true;
        boxClick[6] = true;
        boxClick[7] = true;
        boxClick[8] = true;

        boxList[0].setImageDrawable(null);
        boxList[1].setImageDrawable(null);
        boxList[2].setImageDrawable(null);
        boxList[3].setImageDrawable(null);
        boxList[4].setImageDrawable(null);
        boxList[5].setImageDrawable(null);
        boxList[6].setImageDrawable(null);
        boxList[7].setImageDrawable(null);
        boxList[8].setImageDrawable(null);

        finishLine.setVisibility(View.GONE);

        boxList[0].setClickable(boxClick[0]);
        boxList[1].setClickable(boxClick[1]);
        boxList[2].setClickable(boxClick[2]);
        boxList[3].setClickable(boxClick[3]);
        boxList[4].setClickable(boxClick[4]);
        boxList[5].setClickable(boxClick[5]);
        boxList[6].setClickable(boxClick[6]);
        boxList[7].setClickable(boxClick[7]);
        boxList[8].setClickable(boxClick[8]);

        fields = new boolean[9];
        fields[0] = false;
        fields[1] = false;
        fields[2] = false;
        fields[3] = false;
        fields[4] = false;
        fields[5] = false;
        fields[6] = false;
        fields[7] = false;
        fields[8] = false;

        row1 = new char[3];
        row2 = new char[3];
        row3 = new char[3];
        col1 = new char[3];
        col2 = new char[3];
        col3 = new char[3];
        dia1 = new char[3];
        dia2 = new char[3];

        gameStateString = new String[8];

        if (bot) {
            activateBot();
        }
    }

    private void boxClickable() {
        if (bot) {
            for (int i = 0; i < 9; i++) {
                if (gameSpace[i] != 1) {
                    boxList[i].setClickable(boxClick[i]);
                }
            }
        } else {
            boxList[0].setClickable(false);
            boxList[1].setClickable(false);
            boxList[2].setClickable(false);
            boxList[3].setClickable(false);
            boxList[4].setClickable(false);
            boxList[5].setClickable(false);
            boxList[6].setClickable(false);
            boxList[7].setClickable(false);
            boxList[8].setClickable(false);
        }
    }

    private void finishGame(int i, boolean isPlayer1) {

        switch (i) {
            case 1: {
                Drawable d = getResources().getDrawable(R.drawable.horizontal_line_1);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 2: {
                Drawable d = getResources().getDrawable(R.drawable.horizontal_line_2);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 3: {
                Drawable d = getResources().getDrawable(R.drawable.horizontal_line_3);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 4: {
                Drawable d = getResources().getDrawable(R.drawable.vertical_line_1);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 5: {
                Drawable d = getResources().getDrawable(R.drawable.vertical_line_2);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 6: {
                Drawable d = getResources().getDrawable(R.drawable.vertical_line_3);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 7: {
                Drawable d = getResources().getDrawable(R.drawable.diagonal_line_1);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 8: {
                Drawable d = getResources().getDrawable(R.drawable.diagonal_line_2);
                if (isPlayer1) {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_2_score_background", R.color.yellow)));
                } else {
                    d.setTint(getResources().getColor(sharedPreferences.getInt("player_1_score_background", R.color.yellow)));
                }
                finishLine.setImageDrawable(d);
                finishLine.setVisibility(View.VISIBLE);
                break;
            }
            case 9: {
                break;
            }

            case 10: {
                Toast.makeText(getApplicationContext(), "Game Restarted", Toast.LENGTH_SHORT).show();
                initGame();
                return;
            }
        }

        boxList[0].setClickable(false);
        boxList[1].setClickable(false);
        boxList[2].setClickable(false);
        boxList[3].setClickable(false);
        boxList[4].setClickable(false);
        boxList[5].setClickable(false);
        boxList[6].setClickable(false);
        boxList[7].setClickable(false);
        boxList[8].setClickable(false);

        waitSomeSec(200);
    }

    private boolean isFinished() {
        Log.d("FINISHED", "isFinished called ...........................");
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == 0) {
                    row1[j] = gameState[i][j];
                }
                if (i == 1) {
                    row2[j] = gameState[i][j];
                }
                if (i == 2) {
                    row3[j] = gameState[i][j];
                }
                if (j == 0) {
                    col1[i] = gameState[i][j];
                }
                if (j == 1) {
                    col2[i] = gameState[i][j];
                }
                if (j == 2) {
                    col3[i] = gameState[i][j];
                }
                if (i == j) {
                    dia1[j] = gameState[i][j];
                }
                if (i + j == 2) {
                    dia2[j] = gameState[i][j];
                }

            }
        }

        gameStateString[0] = String.valueOf(row1);
        gameStateString[1] = String.valueOf(row2);
        gameStateString[2] = String.valueOf(row3);
        gameStateString[3] = String.valueOf(col1);
        gameStateString[4] = String.valueOf(col2);
        gameStateString[5] = String.valueOf(col3);
        gameStateString[6] = String.valueOf(dia1);
        gameStateString[7] = String.valueOf(dia2);

        // checking field1, field2 and field3
        if (gameStateString[0].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(1, true);
            return true;
        } else if (gameStateString[0].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(1, false);
            return true;
        }

        // checking field4, field5 and field6
        if (gameStateString[1].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(2, true);
            return true;
        } else if (gameStateString[1].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(2, false);
            return true;
        }

        //checking field7, filed8 and filed9
        if (gameStateString[2].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(3, true);
            return true;
        } else if (gameStateString[2].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(3, false);
            return true;
        }

        //checking field1, field4 and field7
        if (gameStateString[3].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(4, true);
            return true;
        } else if (gameStateString[3].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(4, false);
            return true;
        }

        //checking field2, field5 and field8
        if (gameStateString[4].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(5, true);
            return true;
        } else if (gameStateString[4].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(5, false);
            return true;
        }

        //checking filed3, field6 and field9
        if (gameStateString[5].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(6, true);
            return true;
        } else if (gameStateString[5].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(6, false);
            return true;
        }

        //checking field1, field5 and field9
        if (gameStateString[6].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(7, true);
            return true;
        } else if (gameStateString[6].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(7, false);
            return true;
        }

        //checking filed3, filed5 and filed7
        if (gameStateString[7].equals("ooo")) {
            player_score++;
            updatePlayerScore();
            gameWonState = 0;
            finishGame(8, true);
            return true;
        } else if (gameStateString[7].equals("xxx")) {
            bot_score++;
            updatePlayerScore();
            gameWonState = 1;
            finishGame(8, false);
            return true;
        }

        //checking game draw
        if (checkGameDraw()) {
            gameWonState = 2;
            finishGame(9, false);
            return true;
        }

        return false;
    }

    private int addGameSpace() {
        int sum = 0;
        for (int i : gameSpace) {
            sum += i;
        }
        return sum;
    }

    private boolean checkGameDraw() {
        Log.d("sum of gameSpace : ", "" + addGameSpace());
        if (addGameSpace() == 9) {
            for (String i : gameWinStateString) {
                Log.d("game win state", i);
                for (String j : gameStateString) {
                    Log.d("game state", j);
                    if (j.length() == 3) {
                        if (i.equals(j)) {
                            Log.d("game draw", "false");
                            return false;
                        }
                    } else {
                        Log.d("game draw", "false");
                        return false;
                    }
                }
            }
        } else {
            Log.d("game draw", "false");
            return false;
        }
        Log.d("game draw", "true");
        return true;
    }

    private void waitSomeSec(int delayTime) {

        playerImg1.setAnimation(null);
        playerImg2.setAnimation(null);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                final Dialog dialog = new Dialog(ComputerActivity.this);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setCancelable(false);
                dialog.setContentView(R.layout.finish_layout);
                dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        initGame();
                    }
                });
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

                ImageView image = dialog.findViewById(R.id.player);
                if (gameWonState == 1) {
                    image.setImageDrawable(getResources().getDrawable(sharedPreferences.getInt("player_2_img_with_bot", R.drawable.ic_computer)));
                } else if (gameWonState == 0) {
                    image.setImageDrawable(getResources().getDrawable(sharedPreferences.getInt("player_1_img_with_bot", R.drawable.ic_boy_3)));
                } else if (gameWonState == 2) {
                    image.setImageDrawable(getResources().getDrawable(R.drawable.ic_game_draw));
                }

                MaterialButton dialogButton = dialog.findViewById(R.id.continue_game);
                dialogButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });

                dialog.show();
            }
        }, delayTime);
    }

    private int getAvailableSpace() {
        int[] edgeBox = new int[4];
        edgeBox[0] = 0;
        edgeBox[1] = 2;
        edgeBox[2] = 6;
        edgeBox[3] = 8;

        if (addGameSpace() == 0) {
            return edgeBox[new Random().nextInt(edgeBox.length)];
        }

        if (gameState[1][1] != 'o' && gameSpace[4] != 1) {
            return 4;
        }

        //        row first 'x'
        if (gameState[0][0] == 'x' && gameState[0][1] == 'x' && gameSpace[2] != 1) {
            return 2;
        }

        if (gameState[0][0] == 'x' && gameState[0][2] == 'x' && gameSpace[1] != 1) {
            return 1;
        }

        if (gameState[0][1] == 'x' && gameState[0][2] == 'x' && gameSpace[0] != 1) {
            return 0;
        }
//        row first 'x' end

//        row second
        if (gameState[1][0] == 'x' && gameState[1][1] == 'x' && gameSpace[5] != 1) {
            return 5;
        }

        if (gameState[1][0] == 'x' && gameState[1][2] == 'x' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'x' && gameState[1][2] == 'x' && gameSpace[3] != 1) {
            return 3;
        }
//row second end

//        row third
        if (gameState[2][0] == 'x' && gameState[2][1] == 'x' && gameSpace[8] != 1) {
            return 8;
        }

        if (gameState[2][0] == 'x' && gameState[2][2] == 'x' && gameSpace[7] != 1) {
            return 7;
        }

        if (gameState[2][1] == 'x' && gameState[2][2] == 'x' && gameSpace[6] != 1) {
            return 6;
        }
//        row third end

//        col first
        if (gameState[0][0] == 'x' && gameState[1][0] == 'x' && gameSpace[6] != 1) {
            return 6;
        }

        if (gameState[0][0] == 'x' && gameState[2][0] == 'x' && gameSpace[3] != 1) {
            return 3;
        }

        if (gameState[1][0] == 'x' && gameState[2][0] == 'x' && gameSpace[0] != 1) {
            return 0;
        }
//        col first end

//        col second
        if (gameState[0][1] == 'x' && gameState[1][1] == 'x' && gameSpace[7] != 1) {
            return 7;
        }

        if (gameState[0][1] == 'x' && gameState[2][1] == 'x' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'x' && gameState[2][1] == 'x' && gameSpace[1] != 1) {
            return 1;
        }
//        col second end

//        col third
        if (gameState[0][2] == 'x' && gameState[1][2] == 'x' && gameSpace[8] != 1) {
            return 8;
        }

        if (gameState[0][2] == 'x' && gameState[2][2] == 'x' && gameSpace[5] != 1) {
            return 5;
        }

        if (gameState[1][2] == 'x' && gameState[2][2] == 'x' && gameSpace[2] != 1) {
            return 2;
        }
//        col third end

//        dia first
        if (gameState[0][0] == 'x' && gameState[1][1] == 'x' && gameSpace[8] != 1) {
            return 8;
        }

        if (gameState[0][0] == 'x' && gameState[2][2] == 'x' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'x' && gameState[2][2] == 'x' && gameSpace[0] != 1) {
            return 0;
        }
//        dia first end

//        dia second
        if (gameState[0][2] == 'x' && gameState[1][1] == 'x' && gameSpace[6] != 1) {
            return 6;
        }

        if (gameState[0][2] == 'x' && gameState[2][0] == 'x' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'x' && gameState[2][0] == 'x' && gameSpace[2] != 1) {
            return 2;
        }
//        dia second end
//        for 'x' end

//        for 'o'
//        row first
        if (gameState[0][0] == 'o' && gameState[0][1] == 'o' && gameSpace[2] != 1) {
            return 2;
        }

        if (gameState[0][0] == 'o' && gameState[0][2] == 'o' && gameSpace[1] != 1) {
            return 1;
        }

        if (gameState[0][1] == 'o' && gameState[0][2] == 'o' && gameSpace[0] != 1) {
            return 0;
        }
//        row first end

//        row second
        if (gameState[1][0] == 'o' && gameState[1][1] == 'o' && gameSpace[5] != 1) {
            return 5;
        }

        if (gameState[1][0] == 'o' && gameState[1][2] == 'o' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'o' && gameState[1][2] == 'o' && gameSpace[3] != 1) {
            return 3;
        }
//        row second end

//        row third
        if (gameState[2][0] == 'o' && gameState[2][1] == 'o' && gameSpace[8] != 1) {
            return 8;
        }

        if (gameState[2][0] == 'o' && gameState[2][2] == 'o' && gameSpace[7] != 1) {
            return 7;
        }

        if (gameState[2][1] == 'o' && gameState[2][2] == 'o' && gameSpace[6] != 1) {
            return 6;
        }
//        row third end

//        col first
        if (gameState[0][0] == 'o' && gameState[1][0] == 'o' && gameSpace[6] != 1) {
            return 6;
        }

        if (gameState[0][0] == 'o' && gameState[2][0] == 'o' && gameSpace[3] != 1) {
            return 3;
        }

        if (gameState[1][0] == 'o' && gameState[2][0] == 'o' && gameSpace[0] != 1) {
            return 0;
        }
//        col first end

//        col second
        if (gameState[0][1] == 'o' && gameState[1][1] == 'o' && gameSpace[7] != 1) {
            return 7;
        }

        if (gameState[0][1] == 'o' && gameState[2][1] == 'o' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'o' && gameState[2][1] == 'o' && gameSpace[1] != 1) {
            return 1;
        }
//        col second end

//        col third
        if (gameState[0][2] == 'o' && gameState[1][2] == 'o' && gameSpace[8] != 1) {
            return 8;
        }

        if (gameState[0][2] == 'o' && gameState[2][2] == 'o' && gameSpace[5] != 1) {
            return 5;
        }

        if (gameState[1][2] == 'o' && gameState[2][2] == 'o' && gameSpace[2] != 1) {
            return 2;
        }
//        col third end

//        dia first
        if (gameState[0][0] == 'o' && gameState[1][1] == 'o' && gameSpace[8] != 1) {
            return 8;
        }

        if (gameState[0][0] == 'o' && gameState[2][2] == 'o' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'o' && gameState[2][2] == 'o' && gameSpace[0] != 1) {
            return 0;
        }
//        dia first end

//        dia second
        if (gameState[0][2] == 'o' && gameState[1][1] == 'o' && gameSpace[6] != 1) {
            return 6;
        }

        if (gameState[0][2] == 'o' && gameState[2][0] == 'o' && gameSpace[4] != 1) {
            return 4;
        }

        if (gameState[1][1] == 'o' && gameState[2][0] == 'o' && gameSpace[2] != 1) {
            return 2;
        }
//        dia second end
//        for 'o' end

        ArrayList<Integer> aSpace = new ArrayList<>();
        for (int i = 0; i < gameSpace.length; i++) {

            if (gameSpace[i] != 1) {
                aSpace.add(i);
            }
        }
        Collections.shuffle(aSpace);
        return aSpace.get(0);
    }


    private void activateBot() {
        Log.d("BOT", "activateBot called ...........................");
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                int space = getAvailableSpace();
                boxClick[space] = false;
                boxClickable();
                switch (space) {
                    case 0:
                        gameState[0][0] = 'x';
                        gameSpace[0] = 1;
                        break;
                    case 1:
                        gameState[0][1] = 'x';
                        gameSpace[1] = 1;
                        break;
                    case 2:
                        gameState[0][2] = 'x';
                        gameSpace[2] = 1;
                        break;
                    case 3:
                        gameState[1][0] = 'x';
                        gameSpace[3] = 1;
                        break;
                    case 4:
                        gameState[1][1] = 'x';
                        gameSpace[4] = 1;
                        break;
                    case 5:
                        gameState[1][2] = 'x';
                        gameSpace[5] = 1;
                        break;
                    case 6:
                        gameState[2][0] = 'x';
                        gameSpace[6] = 1;
                        break;
                    case 7:
                        gameState[2][1] = 'x';
                        gameSpace[7] = 1;
                        break;
                    case 8:
                        gameState[2][2] = 'x';
                        gameSpace[8] = 1;
                        break;
                }
                tempBox = boxList[space];
                tempBox.setImageDrawable(bot_flag);
                tempBox.setPressed(true);
                tempBox.setPressed(false);

                if (isFinished()) {
                    Log.d("BOT", "Game finished ...........................");
                    return;
                }

                switchPlayer();
                updatePlayerImg();
                Log.d("BOT", "Waiting for palyer ...........................");
            }

        }, 500);
    }

    private boolean activatePlayer(int position) {
        Log.d("PLAYER", "activatePlayer called ...........................");
        boxClick[position] = false;
        boxClickable();
        switch (position) {
            case 0:
                gameState[0][0] = 'o';
                break;
            case 1:
                gameState[0][1] = 'o';
                break;
            case 2:
                gameState[0][2] = 'o';
                break;
            case 3:
                gameState[1][0] = 'o';
                break;
            case 4:
                gameState[1][1] = 'o';
                break;
            case 5:
                gameState[1][2] = 'o';
                break;
            case 6:
                gameState[2][0] = 'o';
                break;
            case 7:
                gameState[2][1] = 'o';
                break;
            case 8:
                gameState[2][2] = 'o';
                break;
        }
        gameSpace[position] = 1;
        boxList[position].setImageDrawable(human_flag);

        if (isFinished()) {
            Log.d("PLAYER", "Game finished ...........................");
            return true;
        }

        switchPlayer();
        updatePlayerImg();
        Log.d("PLAYER", "Waiting for bot .............................");
        return false;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.box_0: {
                if (!fields[0]) {

                    //player
                    if (activatePlayer(0)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[0] = true;
                }
                break;
            }
            case R.id.box_1: {

                if (!fields[1]) {

                    //player
                    if (activatePlayer(1)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[1] = true;
                }

                break;
            }
            case R.id.box_2: {

                if (!fields[2]) {

                    //player
                    if (activatePlayer(2)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[2] = true;
                }

                break;
            }
            case R.id.box_3: {

                if (!fields[3]) {

                    //player
                    if (activatePlayer(3)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[3] = true;
                }

                break;
            }
            case R.id.box_4: {

                if (!fields[4]) {

                    //player
                    if (activatePlayer(4)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[4] = true;
                }

                break;
            }
            case R.id.box_5: {

                if (!fields[5]) {

                    //player
                    if (activatePlayer(5)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[5] = true;
                }

                break;
            }
            case R.id.box_6: {

                if (!fields[6]) {

                    //player
                    if (activatePlayer(6)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[6] = true;
                }

                break;
            }
            case R.id.box_7: {

                if (!fields[7]) {

                    //player
                    if (activatePlayer(7)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[7] = true;
                }

                break;
            }
            case R.id.box_8: {
                if (!fields[8]) {
                    //player
                    if (activatePlayer(8)) {
                        return;
                    }

                    //bot
                    activateBot();

                    fields[8] = true;
                }

                break;
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(0, 0);
    }

}
