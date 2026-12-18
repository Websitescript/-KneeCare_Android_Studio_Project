package com.kneecare.tracker;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    String[] names = {
        "Ankle toe movement","Knee press","Heel press","Heel slide","VMO strengthening",
        "Straight leg raise (SLR)","Side SLR","Hamstring curl","Prone SLR","Leg extension",
        "Half squats","Cycling","Cross trainer","Back & core strengthening","Walking (no treadmill)"
    };
    String[] instructions = {
        "Point toes away, then pull them gently toward you. 15–20 repetitions.",
        "With leg straight, gently press the back of your knee into a towel. Hold 5 seconds.",
        "Press your heel down into the bed or floor. Hold 5 seconds.",
        "Slide your heel toward your buttocks, then slowly straighten your knee.",
        "Place a small rolled towel under the knee and gently press down. Hold 5 seconds.",
        "Lie on your back. Keep one knee bent; lift the other straight leg gently, then lower.",
        "Lie on your side and lift the top leg without rolling your hips.",
        "Lie on your stomach and bend your knee, bringing heel toward buttocks.",
        "Lie on your stomach and lift the straight leg slightly, then lower slowly.",
        "Sit upright and slowly straighten your knee within a comfortable range.",
        "Hold a stable support. Bend knees a little, keeping knees aligned over feet.",
        "Use a stationary cycle at low resistance if comfortable and approved.",
        "Use a cross trainer at a low, comfortable resistance if approved.",
        "Try a gentle bird-dog: extend opposite arm and leg while keeping your back steady.",
        "Walk on a flat, even surface at a comfortable pace. Avoid treadmill as instructed."
    };
    String[] targets = {
        "15–20 reps","15 reps · hold 5 sec","15 reps · hold 5 sec","15 reps",
        "15 reps · hold 5 sec","10–15 reps","10–15 reps","10–15 reps","10–15 reps",
        "10–15 reps","8–10 reps","5–10 min","5–10 min","8–10 reps each side","5–15 min"
    };

    LinearLayout root, content, list;
    TextView progressText, dateText, painText;
    ProgressBar progress;
    CheckBox[] checks = new CheckBox[15];
    SeekBar painBar;
    CheckBox swellingBox;
    EditText notesBox;
    String date, session="Morning";
    SharedPreferences prefs;
    int blue=Color.rgb(22,91,145), dark=Color.rgb(18,59,99), pale=Color.rgb(239,246,252);
    int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("kneecare",MODE_PRIVATE);
        date=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
        build();
    }
    TextView text(String s,int size,boolean bold,int color){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD);
        t.setPadding(dp(2),dp(5),dp(2),dp(5)); return t;
    }
    LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    LinearLayout row(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    void pad(View v,int a){v.setPadding(dp(a),dp(a),dp(a),dp(a));}
    void build(){
        root=column(); root.setBackgroundColor(Color.WHITE);
        ScrollView scroll=new ScrollView(this);
        content=column(); content.setPadding(dp(16),dp(12),dp(16),dp(24));
        TextView header=text("KneeCare",26,true,Color.WHITE); header.setBackgroundColor(dark); header.setPadding(dp(18),dp(20),dp(18),dp(20));
        root.addView(header,new LinearLayout.LayoutParams(-1,-2));
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);

        content.addView(text("Your daily rehabilitation companion",15,false,Color.DKGRAY));
        LinearLayout dateRow=row();
        dateText=text("Date: "+date,16,true,dark); dateRow.addView(dateText,new LinearLayout.LayoutParams(0,-2,1));
        Button dateBtn=new Button(this); dateBtn.setText("Change"); dateBtn.setOnClickListener(v->{
            Calendar c=Calendar.getInstance();
            try{c.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(date));}catch(Exception e){}
            new DatePickerDialog(this,(view,y,m,d)->{date=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d); build();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
        }); dateRow.addView(dateBtn); content.addView(dateRow);

        content.addView(text("Choose session",16,true,dark));
        Spinner spinner=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Morning","Evening"});
        spinner.setAdapter(adapter); spinner.setSelection(session.equals("Morning")?0:1);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
                String next=pos==0?"Morning":"Evening";
                if(!next.equals(session)){session=next; build();}
            }
        });
        content.addView(spinner);

        LinearLayout card=column(); card.setBackgroundColor(pale); pad(card,14);
        card.addView(text("TODAY'S PROGRESS",13,true,dark));
        progressText=text("0 / 15 completed · 0%",22,true,blue); card.addView(progressText);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setMax(15); progress.setProgress(0);
        card.addView(progress,new LinearLayout.LayoutParams(-1,dp(12)));
        content.addView(card);

        content.addView(text("Exercise checklist",20,true,dark));
        content.addView(text("Tick each exercise when completed. Use the repetitions prescribed by your physiotherapist.",13,false,Color.DKGRAY));
        list=column(); content.addView(list);
        loadSaved();
        for(int i=0;i<15;i++){
            final int idx=i;
            LinearLayout item=column(); item.setBackgroundColor(i%2==0?0xFFF7FAFD:Color.WHITE);
            CheckBox cb=new CheckBox(this); checks[i]=cb; cb.setText(names[i]+"\n"+targets[i]); cb.setTextSize(15); cb.setTextColor(dark);
            cb.setChecked(savedCompleted(i)); cb.setOnCheckedChangeListener((b,checked)->updateProgress());
            item.addView(cb);
            TextView detail=text(instructions[i],13,false,Color.DKGRAY); detail.setPadding(dp(42),0,dp(8),dp(10)); item.addView(detail);
            list.addView(item);
        }
        updateProgress();

        content.addView(text("Knee check-in",20,true,dark));
        content.addView(text("Pain level (0 = no pain, 10 = severe pain)",14,false,Color.DKGRAY));
        painText=text("Pain: "+savedInt("pain",0)+"/10",16,true,blue); content.addView(painText);
        painBar=new SeekBar(this); painBar.setMax(10); painBar.setProgress(savedInt("pain",0));
        painBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){painText.setText("Pain: "+p+"/10");}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        }); content.addView(painBar);
        swellingBox=new CheckBox(this); swellingBox.setText("I noticed swelling today"); swellingBox.setChecked(savedBool("swelling",false)); content.addView(swellingBox);
        content.addView(text("Notes",14,true,dark));
        notesBox=new EditText(this); notesBox.setMinLines(2); notesBox.setGravity(Gravity.TOP); notesBox.setHint("Stiffness, discomfort, walking or other observations...");
        notesBox.setText(savedString("notes","")); content.addView(notesBox);

        Button save=new Button(this); save.setText("SAVE SESSION"); save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue)); save.setTextColor(Color.WHITE);
        save.setOnClickListener(v->saveSession()); content.addView(save);
        Button history=new Button(this); history.setText("VIEW SAVED HISTORY"); history.setOnClickListener(v->showHistory()); content.addView(history);
        TextView safety=text("Safety: Follow your physiotherapist's plan. Do not force painful movements. Stop and seek clinical advice if pain or swelling increases. This app does not replace medical advice.",12,false,Color.DKGRAY);
        safety.setPadding(0,dp(16),0,dp(8)); content.addView(safety);
    }
    String key(){return date+"_"+session;}
    JSONObject record(){
        JSONObject o=new JSONObject();
        try{
            JSONArray a=new JSONArray(); for(CheckBox c:checks)a.put(c!=null&&c.isChecked());
            o.put("completed",a); o.put("pain",painBar.getProgress()); o.put("swelling",swellingBox.isChecked());
            o.put("notes",notesBox.getText().toString()); o.put("date",date); o.put("session",session);
            o.put("count",countDone());
        }catch(Exception e){} return o;
    }
    int countDone(){int n=0;for(CheckBox c:checks)if(c!=null&&c.isChecked())n++;return n;}
    void saveSession(){
        prefs.edit().putString(key(),record().toString()).apply();
        Toast.makeText(this,"Session saved on this device",Toast.LENGTH_SHORT).show();
    }
    JSONObject current(){
        try{return new JSONObject(prefs.getString(key(),"{}"));}catch(Exception e){return new JSONObject();}
    }
    void loadSaved(){}
    boolean savedCompleted(int i){try{return current().getJSONArray("completed").optBoolean(i,false);}catch(Exception e){return false;}}
    int savedInt(String k,int d){return current().optInt(k,d);}
    boolean savedBool(String k,boolean d){return current().optBoolean(k,d);}
    String savedString(String k,String d){return current().optString(k,d);}
    void updateProgress(){
        if(progress==null)return; int n=countDone(); progress.setProgress(n);
        progressText.setText(n+" / 15 completed · "+Math.round(n*100f/15)+"%");
    }
    void showHistory(){
        ArrayList<String> keys=new ArrayList<>(prefs.getAll().keySet()); Collections.sort(keys,Collections.reverseOrder());
        StringBuilder b=new StringBuilder();
        for(String k:keys){try{JSONObject o=new JSONObject(prefs.getString(k,""));b.append(o.optString("date")).append(" · ").append(o.optString("session")).append(" · ").append(o.optInt("count")).append("/15 exercises · Pain ").append(o.optInt("pain")).append("/10\n\n");}catch(Exception e){}}
        if(b.length()==0)b.append("No saved sessions yet. Save a session to start your history.");
        new AlertDialog.Builder(this).setTitle("Saved history").setMessage(b.toString()).setPositiveButton("Close",null).show();
    }
}