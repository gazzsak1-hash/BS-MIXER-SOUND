package com.bs.mixersound;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    MediaPlayer p1, p2;
    float vol1 = 0.8f, vol2 = 0.8f, master = 1f, cross = 0.5f;
    TextView name1, name2;
    Button play1, play2;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        p1 = new MediaPlayer();
        p2 = new MediaPlayer();

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 50, 40, 50);
        root.setBackgroundColor(Color.rgb(18, 18, 18));
        scroll.addView(root);

        TextView title = text("BS MIXER SOUND", 30, Color.rgb(255, 140, 0));
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView sub = text("Mixer Sound Miniatur • Bluetooth Ready", 14, Color.LTGRAY);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        root.addView(text("\nCHANNEL 1", 20, Color.WHITE));
        name1 = text("Belum pilih lagu", 14, Color.LTGRAY);
        root.addView(name1);
        Button pick1 = button("PILIH LAGU CH 1");
        pick1.setOnClickListener(v -> pick(1));
        root.addView(pick1);
        play1 = button("▶ PLAY CH 1");
        play1.setOnClickListener(v -> toggle(p1, play1, "CH 1"));
        root.addView(play1);
        root.addView(text("Volume CH 1", 14, Color.WHITE));
        root.addView(slider(80, v -> { vol1 = v / 100f; applyVolume(); }));

        root.addView(text("\nCHANNEL 2", 20, Color.WHITE));
        name2 = text("Belum pilih lagu", 14, Color.LTGRAY);
        root.addView(name2);
        Button pick2 = button("PILIH LAGU CH 2");
        pick2.setOnClickListener(v -> pick(2));
        root.addView(pick2);
        play2 = button("▶ PLAY CH 2");
        play2.setOnClickListener(v -> toggle(p2, play2, "CH 2"));
        root.addView(play2);
        root.addView(text("Volume CH 2", 14, Color.WHITE));
        root.addView(slider(80, v -> { vol2 = v / 100f; applyVolume(); }));

        root.addView(text("\nCROSSFADE  (CH1 ◀ ▶ CH2)", 16, Color.rgb(255, 140, 0)));
        root.addView(slider(50, v -> { cross = v / 100f; applyVolume(); }));

        root.addView(text("\nMASTER VOLUME", 16, Color.rgb(255, 140, 0)));
        root.addView(slider(100, v -> { master = v / 100f; applyVolume(); }));

        setContentView(scroll);
        applyVolume();
    }

    interface OnSlide { void run(int v); }

    SeekBar slider(int start, OnSlide cb) {
        SeekBar s = new SeekBar(this);
        s.setMax(100);
        s.setProgress(start);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean u) { cb.run(p); }
            public void onStartTrackingTouch(SeekBar sb) {}
            public void onStopTrackingTouch(SeekBar sb) {}
        });
        return s;
    }

    TextView text(String t, int size, int color) {
        TextView tv = new TextView(this);
        tv.setText(t);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setPadding(0, 10, 0, 10);
        return tv;
    }

    Button button(String t) {
        Button btn = new Button(this);
        btn.setText(t);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.rgb(45, 45, 45));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 140);
        lp.setMargins(0, 8, 0, 8);
        btn.setLayoutParams(lp);
        return btn;
    }

    void pick(int code) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("audio/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, code);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {}
        try {
            MediaPlayer p = req == 1 ? p1 : p2;
            p.reset();
            p.setDataSource(this, uri);
            p.setLooping(true);
            p.prepare();
            applyVolume();
            if (req == 1) { name1.setText("Lagu CH1 siap ▶"); play1.setText("▶ PLAY CH 1"); }
            else { name2.setText("Lagu CH2 siap ▶"); play2.setText("▶ PLAY CH 2"); }
        } catch (Exception e) {
            if (req == 1) name1.setText("Gagal buka lagu");
            else name2.setText("Gagal buka lagu");
        }
    }

    void toggle(MediaPlayer p, Button btn, String label) {
        try {
            if (p.isPlaying()) {
                p.pause();
                btn.setText("▶ PLAY " + label);
            } else {
                p.start();
                btn.setText("⏸ PAUSE " + label);
            }
        } catch (Exception e) {
            btn.setText("Pilih lagu dulu " + label);
        }
    }

    void applyVolume() {
        float left = 1f - cross;
        float right = cross;
        if (p1 != null) p1.setVolume(vol1 * master * (0.2f + left), vol1 * master * (0.2f + left));
        if (p2 != null) p2.setVolume(vol2 * master * (0.2f + right), vol2 * master * (0.2f + right));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (p1 != null) p1.release();
        if (p2 != null) p2.release();
    }
}
