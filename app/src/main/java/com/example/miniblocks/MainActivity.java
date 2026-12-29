package com.example.miniblocks;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.*;
import android.view.*;
import android.content.Context;
import java.util.*;

public class MainActivity extends Activity {
  @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(12,16,28)); getWindow().setNavigationBarColor(Color.rgb(12,16,28)); setContentView(new GameView(this)); }

  static class GameView extends View {
    final int C=10,R=20;
    final int[][] board=new int[R][C];
    final int[] colors={0,0xff35c6f4,0xff3978ed,0xffffa33b,0xffffd447,0xff55d889,0xffb56af2,0xfff06482};
    final int[][][] shapes={
      {{0,0},{1,0},{2,0},{3,0}}, {{0,0},{0,1},{1,1},{2,1}}, {{2,0},{0,1},{1,1},{2,1}},
      {{0,0},{1,0},{0,1},{1,1}}, {{1,0},{2,0},{0,1},{1,1}}, {{1,0},{0,1},{1,1},{2,1}}, {{0,0},{1,0},{1,1},{2,1}}
    };
    int type,rot,x,y,score=0,lines=0,level=1; boolean over=false,paused=false;
    long last=0; float cell,ox,oy,boardW,boardH; final Paint p=new Paint(3); final Random rand=new Random();
    final Handler handler=new Handler();
    final Runnable tick=new Runnable(){public void run(){ if(!over&&!paused){ if(!move(0,1)) lock(); invalidate(); } handler.postDelayed(this,Math.max(100,650-(level-1)*45)); }};
    GameView(Context c){super(c);setFocusable(true);setLayerType(View.LAYER_TYPE_SOFTWARE,null);spawn();handler.postDelayed(tick,500);}
    void spawn(){type=rand.nextInt(7);rot=0;x=3;y=0;if(!valid(x,y,rot)){over=true;}}
    int[] point(int i,int rr){int a=shapes[type][i][0],b=shapes[type][i][1];for(int k=0;k<rr;k++){int t=a;a=1-b;b=t;}return new int[]{a,b};}
    boolean valid(int nx,int ny,int rr){for(int i=0;i<4;i++){int[] q=point(i,rr);int xx=nx+q[0],yy=ny+q[1];if(xx<0||xx>=C||yy>=R||(yy>=0&&board[yy][xx]!=0))return false;}return true;}
    boolean move(int dx,int dy){if(valid(x+dx,y+dy,rot)){x+=dx;y+=dy;return true;}return false;}
    void turn(){int nr=(rot+1)%4;if(valid(x,y,nr))rot=nr;else if(valid(x-1,y,nr)){x--;rot=nr;}}
    void lock(){for(int i=0;i<4;i++){int[] q=point(i,rot);int yy=y+q[1],xx=x+q[0];if(yy>=0&&yy<R)board[yy][xx]=type+1;}int n=0;for(int r=R-1;r>=0;r--){boolean full=true;for(int c=0;c<C;c++)if(board[r][c]==0){full=false;break;}if(full){n++;for(int yy=r;yy>0;yy--)board[yy]=board[yy-1].clone();board[0]=new int[C];r++;}}if(n>0){lines+=n;score+=new int[]{0,100,300,500,800}[n]*level;level=lines/10+1;}spawn();}
    void reset(){for(int[] row:board)Arrays.fill(row,0);score=lines=0;level=1;over=paused=false;spawn();invalidate();}
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){cell=Math.min(w/12f,h/29f);boardW=cell*C;boardH=cell*R;ox=(w-boardW)/2;oy=cell*4;}
    void rect(Canvas c,float l,float t,float r,float b,int color,float rad){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRoundRect(l,t,r,b,rad,rad,p);}
    void txt(Canvas c,String s,float x,float y,float size,int color,boolean bold){p.setColor(color);p.setTextSize(size);p.setTypeface(bold?Typeface.create("sans-serif",1):Typeface.create("sans-serif",0));p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(0xff0c101c);float w=getWidth();
      txt(c,"MINIBLOCKS",w/2,cell*1.6f,cell*.9f,0xfff3f6ff,true);
      txt(c,"SCORE   "+score+"       LINES   "+lines, w/2,cell*2.8f,cell*.42f,0xffaab6d4,true);
      rect(c,ox-3,oy-3,ox+boardW+3,oy+boardH+3,0xff29334b,cell*.12f);rect(c,ox,oy,ox+boardW,oy+boardH,0xff141c2e,cell*.06f);
      for(int r=0;r<R;r++)for(int col=0;col<C;col++){float l=ox+col*cell,t=oy+r*cell;rect(c,l+1,t+1,l+cell-1,t+cell-1,board[r][col]==0?0xff202b40:colors[board[r][col]],cell*.08f);}
      if(!over) {int gy=y;while(valid(x,gy+1,rot))gy++;for(int i=0;i<4;i++){int[] q=point(i,rot);float l=ox+(x+q[0])*cell,t=oy+(gy+q[1])*cell;p.setColor(0x668b9bb5);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawRoundRect(l+2,t+2,l+cell-2,t+cell-2,5,5,p);p.setStyle(Paint.Style.FILL);}for(int i=0;i<4;i++){int[] q=point(i,rot);float l=ox+(x+q[0])*cell,t=oy+(y+q[1])*cell;rect(c,l+1,t+1,l+cell-1,t+cell-1,colors[type+1],cell*.08f);}}
      float by=oy+boardH+cell*1.35f;String[] labels={"◀","▼","↻","▶","Ⅱ"};float bw=w/5f;for(int i=0;i<5;i++){float cx=bw*(i+.5f);rect(c,cx-bw*.39f,by-cell*.55f,cx+bw*.39f,by+cell*.55f,0xff273650,cell*.18f);txt(c,labels[i],cx,by+cell*.17f,cell*.75f,0xfff3f6ff,true);}
      txt(c,"LEVEL "+level,w/2,by+cell*1.5f,cell*.4f,0xff8fa0c2,true);
      if(over||paused){rect(c,ox,oy+boardH*.34f,ox+boardW,oy+boardH*.66f,0xee080d18,cell*.15f);txt(c,over?"GAME OVER":"PAUSED",w/2,oy+boardH*.49f,cell*.75f,Color.WHITE,true);txt(c,over?"TAP TO RESTART":"TAP TO RESUME",w/2,oy+boardH*.56f,cell*.3f,0xffb7c4df,true);}
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;float tx=e.getX(),ty=e.getY(),by=oy+boardH+cell*1.35f;if(over){reset();return true;}if(paused){paused=false;invalidate();return true;}if(ty>by-cell&&ty<by+cell){int k=Math.min(4,(int)(tx/(getWidth()/5f)));if(k==0)move(-1,0);if(k==1){if(!move(0,1))lock();}if(k==2)turn();if(k==3)move(1,0);if(k==4)paused=true;}else if(ty<oy+boardH){if(tx<getWidth()*.32f)move(-1,0);else if(tx>getWidth()*.68f)move(1,0);else turn();}invalidate();return true;}
    @Override protected void onDetachedFromWindow(){handler.removeCallbacks(tick);super.onDetachedFromWindow();}
  }
}
