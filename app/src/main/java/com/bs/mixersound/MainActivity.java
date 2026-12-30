package com.bs.mixersound;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    MediaPlayer[] player = new MediaPlayer[2];
    Equalizer[] eq = new Equalizer[2];
    float[] gain = {0.7f, 0.7f}, fader = {0.8f, 0.8f}, pan = {0f, 0f
