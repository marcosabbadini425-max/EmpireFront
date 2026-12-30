package com.empirefront.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        setContentView(new GameView());
    }

    final class GameView extends View {
        final Paint p = new Paint(3);
        final Random random = new Random();
        final int BLUE=Color.rgb(48,145,255), RED=Color.rgb(239,75,83), GREEN=Color.rgb(54,190,130), GOLD=Color.rgb(245,181,62);
        final int BG=Color.rgb(9,15,29), PANEL=Color.rgb(19,29,49), WHITE=Color.rgb(239,245,255);
        float[] nx={.13f,.31f,.50f,.69f,.87f,.30f,.70f}, ny={.50f,.27f,.50f,.27f,.50f,.75f,.75f};
        int[] owner=new int[7], troops=new int[7];
        float[] radius={37,34,40,34,37,34,34};
        ArrayList<Army> armies=new ArrayList<>();
        int selected=-1, level=1, score=0;
        long last=System.currentTimeMillis(), aiClock=0;
        boolean started=false, ended=false, won=false;
        String banner="TOCA PARA COMENZAR";

        class Army { int from,to,side,count; float progress; Army(int f,int t,int s,int c){from=f;to=t;side=s;count=c;} }

        GameView(){ super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE,null); reset(); }
        void reset(){
            for(int i=0;i<7;i++){owner[i]=0;troops[i]=12;}
            owner[0]=1; troops[0]=28; owner[4]=2; troops[4]=25;
            owner[2]=0; troops[2]=12;
            owner[1]=0; owner[3]=0; owner[5]=0; owner[6]=0;
            armies.clear(); selected=-1; ended=false; started=false; won=false;
            banner="TOCA PARA COMENZAR"; last=System.currentTimeMillis(); aiClock=last;
        }
        int color(int side){return side==1?BLUE:side==2?RED:side==3?GREEN:GOLD;}
        float x(int i){return nx[i]*getWidth();}
        float y(int i){return ny[i]*getHeight();}
        void text(Canvas c,String s,float x,float y,float size,int col,boolean bold){
            p.setColor(col);p.setTextSize(size);p.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c); float w=getWidth(),h=getHeight();
            p.setColor(BG);c.drawColor(BG);
            p.setColor(Color.rgb(20,34,56));p.setStrokeWidth(1);
            for(int i=0;i<10;i++){c.drawLine(i*w/10,0,i*w/10,h,p);c.drawLine(0,i*h/10,w,i*h/10,p);}
            // Decorative links
            p.setColor(Color.rgb(37,52,75));p.setStrokeWidth(3);
            int[][] links={{0,1},{1,2},{2,3},{3,4},{1,5},{5,2},{2,6},{6,3},{5,6}};
            for(int[] a:links)c.drawLine(x(a[0]),y(a[0]),x(a[1]),y(a[1]),p);
            // armies
            for(Army a:armies){float ax=x(a.from)+(x(a.to)-x(a.from))*a.progress, ay=y(a.from)+(y(a.to)-y(a.from))*a.progress;
                p.setColor(color(a.side));c.drawCircle(ax,ay,8,p);text(c,""+a.count,ax,ay-13,13,WHITE,true);}
            for(int i=0;i<7;i++){
                p.setColor(Color.argb(80,0,0,0));c.drawCircle(x(i)+3,y(i)+5,radius[i]+5,p);
                p.setColor(color(owner[i]));c.drawCircle(x(i),y(i),radius[i]+2,p);
                p.setColor(Color.rgb(22,31,48));c.drawCircle(x(i),y(i),radius[i]-5,p);
                if(i==selected){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(WHITE);c.drawCircle(x(i),y(i),radius[i]+9,p);p.setStyle(Paint.Style.FILL);}
                text(c,""+troops[i],x(i),y(i)+7,20,WHITE,true);
                text(c,owner[i]==1?"AZUL":owner[i]==2?"ROJO":owner[i]==3?"VERDE":owner[i]==4?"ORO":"NEUTRAL",x(i),y(i)+radius[i]+20,10,Color.LTGRAY,true);
            }
            p.setColor(PANEL);c.drawRoundRect(new RectF(16,12,w-16,55),14,14,p);
            text(c,"EMPIRE FRONT",w/2,36,19,WHITE,true);
            text(c,"NIVEL "+level+"     TERRITORIOS "+owned(1)+"/7     PUNTOS "+score,w/2,76,13,Color.rgb(177,197,225),true);
            if(!started||ended){
                p.setColor(Color.argb(210,5,9,18));c.drawRect(0,0,w,h,p);
                p.setColor(PANEL);c.drawRoundRect(new RectF(w*.23f,h*.27f,w*.77f,h*.73f),22,22,p);
                text(c,ended?(won?"¡VICTORIA!":"DERROTA"):"EMPIRE FRONT",w/2,h*.43f,31,WHITE,true);
                text(c,ended?"Toca para continuar":"Conquista los territorios enemigos",w/2,h*.53f,17,Color.LTGRAY,false);
                text(c,ended?"Nivel "+level+"  ·  Puntuación "+score:banner,w/2,h*.63f,15,GOLD,true);
            }
        }
        int owned(int side){int n=0;for(int v:owner)if(v==side)n++;return n;}
        void send(int from,int to){
            if(from==to||owner[from]!=1||troops[from]<2)return;
            int n=Math.max(1,(int)(troops[from]*.65f));troops[from]-=n;armies.add(new Army(from,to,1,n));selected=-1;
        }
        void tick(){
            long now=System.currentTimeMillis();float dt=Math.min(.05f,(now-last)/1000f);last=now;
            if(!started||ended)return;
            for(int i=0;i<7;i++)if(owner[i]!=0)troops[i]=Math.min(99,troops[i]+(int)(dt*(1.0f+level*.025f)));
            for(int i=armies.size()-1;i>=0;i--){
                Army a=armies.get(i);a.progress+=dt*(.34f+level*.002f);
                if(a.progress>=1){int def=troops[a.to];if(owner[a.to]==a.side)troops[a.to]=Math.min(99,def+a.count);else if(a.count>def){owner[a.to]=a.side;troops[a.to]=a.count-def; if(a.side==1)score+=100;}else troops[a.to]=def-a.count;armies.remove(i);}
            }
            if(now-aiClock>2400){aiClock=now;int from=4; if(owner[from]==2&&troops[from]>9){int target=-1;float best=999;for(int j=0;j<7;j++)if(owner[j]!=2&&troops[j]<best){best=troops[j];target=j;}if(target>=0){int n=troops[from]*2/3;troops[from]-=n;armies.add(new Army(from,target,2,n));}}}
            if(owned(2)==0){ended=true;won=true;score+=level*250;}
            if(owned(1)==0){ended=true;won=false;}
            if(ended)banner=won?"¡Territorio conquistado!":"El enemigo ha vencido";
            invalidate();
        }
        @Override public void computeScroll(){super.computeScroll();postInvalidateDelayed(16);tick();}
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN){
                float tx=e.getX(),ty=e.getY();
                if(!started){if(ended){if(won)level++;else level=Math.max(1,level);reset();}started=true;invalidate();return true;}
                int hit=-1;for(int i=0;i<7;i++)if(Math.hypot(tx-x(i),ty-y(i))<radius[i]+18){hit=i;break;}
                if(hit>=0){if(selected<0){if(owner[hit]==1)selected=hit;}else if(owner[hit]==1)selected=hit;else send(selected,hit);}
                invalidate();return true;
            }
            return true;
        }
    }
}
