package com.carromai.helper;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(20, 24, 30));
        getWindow().setNavigationBarColor(Color.rgb(20, 24, 30));
        setContentView(new BoardView());
    }

    static class BoardView extends View {
        Paint p = new Paint(3);
        float strikerX = 0.5f, strikerY = 0.78f;
        float[] coinsX = {0.50f,0.44f,0.56f,0.47f,0.53f,0.41f,0.59f};
        float[] coinsY = {0.50f,0.50f,0.50f,0.44f,0.56f,0.44f,0.56f};
        boolean dragging = false;
        BoardView(Activity a) { super(a); }
        BoardView() { super(null); }
        void paint(Canvas c, int color, Paint.Style style, float width) {
            p.setColor(color); p.setStyle(style); p.setStrokeWidth(width);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            c.drawColor(Color.rgb(20,24,30));
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            p.setTextSize(26); p.setColor(Color.WHITE);
            c.drawText("CARROM AI HELPER", 24, 48, p);
            p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            p.setTextSize(13); p.setColor(Color.LTGRAY);
            c.drawText("DEMO AIM GUIDE  •  Drag the striker to reposition",24,72,p);

            float size=Math.min(w-36,h*0.62f), left=(w-size)/2, top=h*0.17f;
            RectF board=new RectF(left,top,left+size,top+size);
            paint(c,Color.rgb(168,112,62),Paint.Style.FILL,1); c.drawRoundRect(board,18,18,p);
            RectF inner=new RectF(left+size*.09f,top+size*.09f,left+size*.91f,top+size*.91f);
            paint(c,Color.rgb(238,205,151),Paint.Style.FILL,1); c.drawRect(inner,p);
            paint(c,Color.rgb(95,53,31),Paint.Style.STROKE,4); c.drawRect(inner,p);
            float r=size*.035f;
            for(int i=0;i<4;i++){
                float px=(i%2==0)?left+size*.07f:left+size*.93f;
                float py=(i<2)?top+size*.07f:top+size*.93f;
                paint(c,Color.rgb(30,25,22),Paint.Style.FILL,1); c.drawCircle(px,py,r*1.65f,p);
            }
            paint(c,Color.rgb(170,70,50),Paint.Style.STROKE,2);
            c.drawCircle(w/2,top+size/2,size*.13f,p);
            c.drawCircle(w/2,top+size/2,size*.055f,p);

            // Five illustrative aim paths from the movable striker.
            float sx=left+strikerX*size, sy=top+strikerY*size;
            int[] lineColors={Color.rgb(20,130,255),Color.rgb(0,170,130),Color.rgb(240,150,30),Color.rgb(180,90,230),Color.rgb(230,70,90)};
            for(int i=0;i<5;i++){
                double angle=Math.toRadians(-112+i*13);
                float ex=sx+(float)Math.cos(angle)*size*.62f;
                float ey=sy+(float)Math.sin(angle)*size*.62f;
                paint(c,lineColors[i],Paint.Style.STROKE,3);
                p.setAlpha(190); c.drawLine(sx,sy,ex,ey,p); p.setAlpha(255);
            }
            for(int i=0;i<coinsX.length;i++){
                float cx=left+coinsX[i]*size, cy=top+coinsY[i]*size;
                paint(c,(i==0)?Color.rgb(190,40,40):((i%2==0)?Color.WHITE:Color.rgb(35,35,38)),Paint.Style.FILL,1);
                c.drawCircle(cx,cy,size*.022f,p);
                paint(c,Color.rgb(150,105,60),Paint.Style.STROKE,2);
                c.drawCircle(cx,cy,size*.022f,p);
            }
            paint(c,Color.rgb(30,110,230),Paint.Style.FILL,1); c.drawCircle(sx,sy,size*.035f,p);
            paint(c,Color.WHITE,Paint.Style.STROKE,3); c.drawCircle(sx,sy,size*.035f,p);

            float panelY=top+size+34;
            p.setColor(Color.WHITE); p.setTextSize(18); p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("Aim line preview",24,panelY,p);
            p.setTypeface(Typeface.DEFAULT); p.setTextSize(14); p.setColor(Color.LTGRAY);
            c.drawText("Touch and drag the blue striker on the board.",24,panelY+28,p);
            c.drawText("The coloured paths are sample guide lines.",24,panelY+50,p);
            p.setColor(Color.rgb(255,190,70));
            c.drawText("Prototype: manual positioning only",24,panelY+84,p);
            p.setColor(Color.LTGRAY); p.setTextSize(12);
            c.drawText("Live Carrom Pool screen detection and automatic",24,panelY+116,p);
            c.drawText("chain-collision prediction are not included yet.",24,panelY+134,p);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            float w=getWidth(), h=getHeight(), size=Math.min(w-36,h*.62f);
            float left=(w-size)/2, top=h*.17f;
            if(e.getAction()==MotionEvent.ACTION_DOWN || e.getAction()==MotionEvent.ACTION_MOVE){
                if(e.getY()>=top && e.getY()<=top+size && e.getX()>=left && e.getX()<=left+size){
                    strikerX=Math.max(.12f,Math.min(.88f,(e.getX()-left)/size));
                    strikerY=Math.max(.12f,Math.min(.88f,(e.getY()-top)/size));
                    invalidate();
                }
                return true;
            }
            return true;
        }
    }
}
