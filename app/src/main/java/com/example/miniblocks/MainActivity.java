package com.example.miniblocks;
import android.app.*;import android.os.*;import android.graphics.*;import android.view.*;import java.util.*;
public class MainActivity extends Activity{
 public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);setContentView(new Arena(this));}
 static class Foe{float x,hp=70,flash;Foe(float x){this.x=x;}}
 static class Arena extends View{
 Paint p=new Paint(3);Handler h=new Handler();Random rng=new Random();ArrayList<Foe> foes=new ArrayList<>();HashMap<Integer,PointF> touches=new HashMap<>();
 float x=150,y=405,vx,vy,hp=100,attack,invuln,spawn=1,clock;int face=1,kills=0,wave=1;boolean l,r,j,a,dead=false,paused=false,prevJump=false;
 Runnable loop=new Runnable(){public void run(){step();invalidate();h.postDelayed(this,16);}};
 Arena(Activity c){super(c);h.post(loop);}
 void step(){if(dead||paused)return;float dt=.016f;clock+=dt;attack=Math.max(0,attack-dt);invuln=Math.max(0,invuln-dt);float d=(r?1:0)-(l?1:0);if(d!=0){vx+=d*900*dt;face=d>0?1:-1;}else vx*=.82f;vx=Math.max(-240,Math.min(240,vx));if(j&&!prevJump&&y>=404)vy=-530;prevJump=j;vy+=1250*dt;x=Math.max(35,Math.min(925,x+vx*dt));y+=vy*dt;if(y>405){y=405;vy=0;}if(a&&attack<=0){attack=.38f;for(Foe f:foes)if(Math.abs(f.x-x)<115&&(f.x-x)*face>-25){f.hp-=45;f.flash=.16f;f.x+=face*35;if(f.hp<=0){f.hp=0;kills++;}}}spawn-=dt;if(spawn<=0){foes.add(new Foe(rng.nextBoolean()?1000:-40));spawn=Math.max(1.1f,2.5f-kills*.025f);}for(Foe f:foes){f.flash=Math.max(0,f.flash-dt);if(Math.abs(f.x-x)>43)f.x+=Math.signum(x-f.x)*85*dt;else if(invuln<=0){hp-=12;invuln=.7f;if(hp<=0){hp=0;dead=true;}}}foes.removeIf(f->f.hp<=0);wave=1+kills/8;}
 void reset(){foes.clear();x=150;y=405;vx=vy=0;hp=100;attack=invuln=0;spawn=1;kills=0;wave=1;dead=paused=false;}
 void line(Canvas c,float x1,float y1,float x2,float y2,int col,float sw){p.setColor(col);p.setStrokeWidth(sw);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x1,y1,x2,y2,p);}
 void txt(Canvas c,String s,float x,float y,int size,int col){p.setColor(col);p.setTextSize(size);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
 void stick(Canvas c,float x,float y,int dir,int col,boolean swing){p.setColor(col);c.drawCircle(x,y-61,13,p);line(c,x,y-47,x,y-18,col,6);line(c,x,y-38,x-dir*17,y-22,col,5);line(c,x,y-38,x+dir*(swing?60:19),y-(swing?54:22),swing?0xff8beaff:col,6);line(c,x,y-18,x-12,y,col,6);line(c,x,y-18,x+12,y,col,6);}
 void round(Canvas c,float x,float y,float w,float hh,int col){p.setColor(col);c.drawRoundRect(x,y,x+w,y+hh,8,8,p);}
 protected void onDraw(Canvas raw){Canvas c=raw;c.save();c.scale(getWidth()/960f,getHeight()/540f);c.drawColor(0xff090f1b);for(int i=0;i<9;i++){round(c,i*120,65,78,350,0xff142239);line(c,i*120+10,85,i*120+10,410,0xff29435b,2);}round(c,0,425,960,115,0xff1b293b);round(c,0,425,960,5,0xff49bfd2);for(Foe f:foes){stick(c,f.x,405,f.x<x?1:-1,f.flash>0?Color.WHITE:0xffff6678,false);round(c,f.x-22,300,44,6,0xff482b3a);round(c,f.x-22,300,44*f.hp/70,6,0xffff6678);}stick(c,x,y,face,invuln>0?0xff9beaff:Color.WHITE,attack>.18f);
 round(c,24,20,240,18,0xff29384e);round(c,24,20,240*hp/100,18,0xffee596b);txt(c,"VITALS",120,15,12,0xffb9cbe0);txt(c,"SECTOR "+wave,480,35,18,0xffb9d5e9);txt(c,"ELIMINATIONS "+kills,835,35,16,0xffd4e4f2);
 control(c,95,478,"◀",l);control(c,205,478,"▶",r);control(c,745,478,"JUMP",j);control(c,865,478,"HIT",a);
 if(dead||paused){round(c,260,175,440,190,0xe90a1423);txt(c,dead?"DEFEATED":"PAUSED",480,240,32,Color.WHITE);txt(c,dead?"TAP TO RESTART":"TAP TO RESUME",480,285,17,0xffa8c5dc);}txt(c,"FAN PROTOTYPE 0.1",480,530,11,0xff71859e);c.restore();}
 void control(Canvas c,float x,float y,String s,boolean active){p.setColor(active?0xff287e98:0xff293b54);c.drawCircle(x,y,39,p);p.setStyle(Paint.Style.STROKE);p.setColor(0xff7898b4);c.drawCircle(x,y,39,p);p.setStyle(Paint.Style.FILL);txt(c,s,x,y+6,s.length()>2?15:27,Color.WHITE);}
 void refresh(){l=r=j=a=false;for(PointF f:touches.values()){float xx=f.x*960/getWidth(),yy=f.y*540/getHeight();if(yy>420){if(xx<150)l=true;else if(xx<275)r=true;else if(xx>800)a=true;else if(xx>650)j=true;}}}
 public boolean onTouchEvent(MotionEvent e){int act=e.getActionMasked(),i=e.getActionIndex(),id=e.getPointerId(i);if(act==0||act==5){float xx=e.getX(i)*960/getWidth(),yy=e.getY(i)*540/getHeight();if((dead||paused)&&xx>260&&xx<700&&yy>170&&yy<370){if(dead)reset();else paused=false;invalidate();return true;}touches.put(id,new PointF(e.getX(i),e.getY(i)));}else if(act==2){for(int k=0;k<e.getPointerCount();k++)touches.put(e.getPointerId(k),new PointF(e.getX(k),e.getY(k)));}else if(act==1||act==6||act==3){touches.remove(id);if(act==1||act==3)touches.clear();}refresh();return true;}
 protected void onDetachedFromWindow(){h.removeCallbacks(loop);super.onDetachedFromWindow();}
 }
}