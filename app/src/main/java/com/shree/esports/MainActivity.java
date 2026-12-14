package com.shree.esports;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import android.text.InputType;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    LinearLayout root, content;
    String playerName="Gamer", playerUID="Not Added";
    int balance=0;
    final int BG=Color.rgb(8,8,13), CARD=Color.rgb(19,17,28), PURPLE=Color.rgb(145,75,255), WHITE=Color.WHITE, MUTED=Color.rgb(174,168,190);
    FirebaseAuth auth;
    String verificationId;
    PhoneAuthProvider.ForceResendingToken resendToken;
    boolean signingIn=false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        android.content.SharedPreferences p=getSharedPreferences("shree_esports",MODE_PRIVATE);
        playerName=p.getString("player_name","Gamer");
        playerUID=p.getString("player_uid","Not Added");
        balance=p.getInt("demo_balance",0);
        auth=FirebaseAuth.getInstance();
        if(auth.getCurrentUser()!=null) showHome(); else showLogin();
    }

    GradientDrawable shape(int color,int stroke,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);
        return d;
    }
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    void setup(String heading) {
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        root.setPadding(dp(18),dp(12),dp(18),dp(8));
        TextView brand=text("SHREE  eSPORTS",21,WHITE,true); brand.setGravity(Gravity.CENTER);
        brand.setPadding(0,dp(8),0,dp(16)); root.addView(brand,new LinearLayout.LayoutParams(-1,-2));
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(0,dp(4),0,dp(20));
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        if(heading!=null) title(heading);
    }
    void title(String s){TextView t=text(s,25,WHITE,true); t.setPadding(dp(2),dp(8),0,dp(14)); content.addView(t);}
    void label(String s){TextView t=text(s,14,MUTED,false); t.setPadding(dp(3),dp(7),0,dp(7)); content.addView(t);}
    void line(){View v=new View(this);v.setBackgroundColor(Color.rgb(48,39,62));content.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
    void gap(int h){View v=new View(this);content.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    LinearLayout card(String heading,String detail) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16),dp(14),dp(16),dp(14));
        c.setBackground(shape(CARD,PURPLE,17));
        if(heading!=null){TextView h=text(heading,17,WHITE,true);c.addView(h);}
        if(detail!=null){TextView d=text(detail,13,MUTED,false);d.setPadding(0,dp(6),0,0);c.addView(d);}
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(10));content.addView(c,p);return c;
    }
    Button button(String s,Runnable action) {
        Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setTextSize(14);b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(PURPLE,0,13));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.setMargins(0,dp(6),0,dp(6));
        content.addView(b,p);b.setOnClickListener(v->action.run());return b;
    }
    EditText field(String hint,int type) {
        EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(WHITE);e.setHintTextColor(MUTED);
        e.setHint(hint);e.setTextSize(15);e.setInputType(type);e.setPadding(dp(14),0,dp(14),0);
        e.setBackground(shape(CARD,PURPLE,12));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.setMargins(0,dp(6),0,dp(9));content.addView(e,p);return e;
    }
    void back(){button("←  BACK TO HOME",this::showHome);}
    void showLogin() {
        verificationId=null; setup(null);gap(28);
        TextView hero=text("ENTER THE ARENA",29,WHITE,true);hero.setGravity(Gravity.CENTER);content.addView(hero);
        TextView sub=text("Your gaming journey starts here.",14,MUTED,false);sub.setGravity(Gravity.CENTER);content.addView(sub);
        gap(26);card("WELCOME PLAYER","Login securely with your mobile number.");
        label("MOBILE NUMBER"); EditText phone=field("+91  10-digit mobile number",InputType.TYPE_CLASS_PHONE);
        label("OTP VERIFICATION");EditText otp=field("Enter 6-digit OTP",InputType.TYPE_CLASS_NUMBER);otp.setVisibility(View.GONE);
        TextView status=text("",13,Color.YELLOW,false);status.setPadding(dp(4),dp(8),0,dp(8));content.addView(status);
        Button send=button("SEND OTP",()->{
            String number=phone.getText().toString().trim().replaceAll("[^0-9]","");
            if(number.startsWith("91")&&number.length()==12)number=number.substring(2);
            else if(number.startsWith("0")&&number.length()==11)number=number.substring(1);
            if(number.length()!=10){phone.setError("Enter valid 10-digit mobile number");return;}
            send.setEnabled(false);status.setText("Sending OTP...");
            PhoneAuthOptions options=PhoneAuthOptions.newBuilder(auth).setPhoneNumber("+91"+number)
                .setTimeout(60L,TimeUnit.SECONDS).setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                    @Override public void onVerificationCompleted(PhoneAuthCredential c){status.setText("Phone verified. Signing in...");signIn(c,status);}
                    @Override public void onVerificationFailed(FirebaseException e){send.setEnabled(true);status.setText("OTP error: "+e.getMessage());}
                    @Override public void onCodeSent(String id,PhoneAuthProvider.ForceResendingToken token){
                        verificationId=id;resendToken=token;otp.setVisibility(View.VISIBLE);verify.setVisibility(View.VISIBLE);
                        send.setEnabled(true);send.setText("RESEND OTP");status.setText("OTP sent. Check your SMS.");
                    }
                }).build();
            PhoneAuthProvider.verifyPhoneNumber(options);
        });
        Button verify=button("VERIFY OTP",()->{
            String code=otp.getText().toString().trim();
            if(verificationId==null){status.setText("Please request OTP first.");return;}
            if(code.length()!=6){otp.setError("Enter 6-digit OTP");return;}
            verify.setEnabled(false);status.setText("Verifying OTP...");
            signIn(PhoneAuthProvider.getCredential(verificationId,code),status);
        });verify.setVisibility(View.GONE);
    }
    void signIn(PhoneAuthCredential credential,TextView status){
        if(signingIn)return;signingIn=true;
        auth.signInWithCredential(credential).addOnCompleteListener(this,task->{
            signingIn=false;
            if(task.isSuccessful()){
                FirebaseUser u=auth.getCurrentUser();
                if(u!=null&&u.getPhoneNumber()!=null)getSharedPreferences("shree_esports",MODE_PRIVATE).edit().putString("phone_number",u.getPhoneNumber()).apply();
                showHome();
            }else status.setText("OTP verification failed: "+(task.getException()!=null?task.getException().getMessage():"Try again."));
        });
    }
    void showHome(){
        setup(null);
        LinearLayout hero=card("HEY, "+playerName.toUpperCase()+" 👋","YOUR GAMING. YOUR GLORY.");
        TextView welcome=text("READY TO PLAY?",26,WHITE,true);welcome.setPadding(0,dp(10),0,dp(12));hero.addView(welcome);
        TextView uid=text("PLAYER UID  •  "+playerUID,12,MUTED,false);hero.addView(uid);
        LinearLayout wallet=card("MY WALLET","Available demo balance");
        TextView amount=text("₹ "+balance,30,WHITE,true);wallet.addView(amount);
        label("EXPLORE");
        button("🏆   TOURNAMENTS",this::tournaments);
        button("🎮   JOIN MATCH",this::joinMatch);
        button("📊   LEADERBOARD",this::leaderboard);
        button("👤   MY PROFILE",this::profile);
        button("💜   MY WALLET",this::wallet);
        gap(10);
        Button logout=button("LOG OUT",()->new AlertDialog.Builder(this).setTitle("Log out?")
            .setMessage("You will need an OTP to log in again.").setNegativeButton("CANCEL",null)
            .setPositiveButton("LOG OUT",(d,w)->{auth.signOut();showLogin();}).show());
        logout.setBackground(shape(Color.rgb(52,35,65),PURPLE,13));
    }
    void tournaments(){
        setup("TOURNAMENTS");
        card("BGMI SOLO","Entry Fee  •  Not announced\nPrize Pool  •  Not announced\nStatus  •  Coming Soon");
        card("FREE FIRE","Entry Fee  •  Not announced\nPrize Pool  •  Not announced\nStatus  •  Coming Soon");
        label("Tournament registration will open after server connection.");
        back();
    }
    void joinMatch(){
        setup("JOIN MATCH");card("ENTER THE ARENA","Enter room details shared by the organiser.");
        EditText room=field("Room ID",InputType.TYPE_CLASS_TEXT);
        EditText pass=field("Room Password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("SUBMIT DETAILS",()->{
            if(room.getText().toString().trim().isEmpty()){room.setError("Room ID is required");return;}
            if(pass.getText().toString().trim().isEmpty()){pass.setError("Password is required");return;}
            new AlertDialog.Builder(this).setTitle("Not connected").setMessage("Live match joining is not connected to a server yet.").setPositiveButton("OK",null).show();
        });back();
    }
    void leaderboard(){setup("LEADERBOARD");card("TOP PLAYERS","Leaderboard data is not available yet.\nIt will appear after match results are connected.");back();}
    void profile(){
        setup("MY PROFILE");card("PLAYER PROFILE","Your gaming identity");
        card("PLAYER NAME",playerName);card("GAME UID",playerUID);
        button("EDIT PROFILE",()->{
            LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(8),dp(8),dp(8),0);
            EditText n=new EditText(this);n.setHint("Player Name");n.setText(playerName.equals("Gamer")?"":playerName);
            EditText u=new EditText(this);u.setHint("Game UID");u.setText(playerUID.equals("Not Added")?"":playerUID);
            form.addView(n);form.addView(u);
            new AlertDialog.Builder(this).setTitle("Edit Profile").setView(form)
                .setPositiveButton("SAVE",(d,w)->{String a=n.getText().toString().trim(),b=u.getText().toString().trim();if(!a.isEmpty())playerName=a;if(!b.isEmpty())playerUID=b;
                    getSharedPreferences("shree_esports",MODE_PRIVATE).edit().putString("player_name",playerName).putString("player_uid",playerUID).apply();profile();})
                .setNegativeButton("CANCEL",null).show();
        });back();
    }
    void wallet(){
        setup("MY WALLET");LinearLayout c=card("AVAILABLE BALANCE","Demo wallet");
        TextView a=text("₹ "+balance,34,WHITE,true);c.addView(a);
        label("This is a display-only demo wallet. No real money is stored.");
        button("ADD MONEY",()->new AlertDialog.Builder(this).setTitle("Payments unavailable").setMessage("Payment gateway and secure server are not configured yet.").setPositiveButton("OK",null).show());
        button("TRANSACTION HISTORY",()->new AlertDialog.Builder(this).setTitle("Transaction History").setMessage("No transactions recorded.").setPositiveButton("OK",null).show());back();
    }
    @Override public void onBackPressed(){if(auth!=null&&auth.getCurrentUser()==null)super.onBackPressed();else showHome();}
}
