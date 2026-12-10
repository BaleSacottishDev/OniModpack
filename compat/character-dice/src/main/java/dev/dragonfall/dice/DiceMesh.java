package dev.dragonfall.dice;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import java.util.*;

public final class DiceMesh {
    private final double[][] vertices,normals;
    private final int[][] faces;
    private DiceMesh(double[][] raw,int[][] faces){
        this.faces=faces;double[] center={0,0,0};for(int index:faces[0])center=add(center,raw[index]);center=mul(center,1d/3);
        double[] n=unit(center),up=unit(sub(raw[faces[0][0]],center)),right=unit(cross(up,n));
        vertices=Arrays.stream(raw).map(v->new double[]{dot(v,right),dot(v,up),dot(v,n)}).toArray(double[][]::new);
        normals=Arrays.stream(faces).map(f->unit(add(add(vertices[f[0]],vertices[f[1]]),vertices[f[2]]))).toArray(double[][]::new);
    }
    public static DiceMesh clazz(){double p=(1+Math.sqrt(5))/2;double[][] raw={{-1,p,0},{1,p,0},{-1,-p,0},{1,-p,0},{0,-1,p},{0,1,p},{0,-1,-p},{0,1,-p},{p,0,-1},{p,0,1},{-p,0,-1},{-p,0,1}};return new DiceMesh(Arrays.stream(raw).map(DiceMesh::unit).toArray(double[][]::new),new int[][]{{0,11,5},{0,5,1},{0,1,7},{0,7,10},{0,10,11},{1,5,9},{5,11,4},{11,10,2},{10,7,6},{7,1,8},{3,9,4},{3,4,2},{3,2,6},{3,6,8},{3,8,9},{4,9,5},{2,4,11},{6,2,10},{8,6,7},{9,8,1}});}
    private static final Map<Integer,DiceMesh> CACHE=new HashMap<>();
    /** A die whose face count matches the pool: icosahedron for 20, otherwise the convex hull of n=(faces+4)/2
     *  evenly spread sphere points (a triangulated hull of n points has 2n-4 faces). Odd pools get one extra face,
     *  whose number wraps. Built once per size. */
    public static DiceMesh of(int sides){
        int faces=Math.max(4,sides+(sides&1));
        return CACHE.computeIfAbsent(faces,f->f==20?clazz():hull(f));
    }
    private static DiceMesh hull(int faceCount){int n=(faceCount+4)/2;double[][] raw=new double[n][];for(int i=0;i<n;i++){double y=1-2*(i+.5)/n,r=Math.sqrt(1-y*y),a=i*Math.PI*(3-Math.sqrt(5));raw[i]=new double[]{r*Math.cos(a),y,r*Math.sin(a)};}List<int[]> faces=new ArrayList<>();
        for(int a=0;a<n-2;a++)for(int b=a+1;b<n-1;b++)for(int c=b+1;c<n;c++){double[] nv=cross(sub(raw[b],raw[a]),sub(raw[c],raw[a]));boolean pos=false,neg=false;for(int j=0;j<n;j++){if(j==a||j==b||j==c)continue;double d=dot(nv,sub(raw[j],raw[a]));pos|=d>1e-7;neg|=d< -1e-7;if(pos&&neg)break;}if(!(pos&&neg))faces.add(dot(nv,raw[a])>0?new int[]{a,b,c}:new int[]{a,c,b});}if(faces.size()!=faceCount)throw new IllegalStateException("D"+faceCount+" hull has "+faces.size()+" faces");return new DiceMesh(raw,faces.toArray(int[][]::new));}
    public void draw(GuiGraphics g,Font font,float cx,float cy,float size,double seconds,int value,int sides,boolean started,boolean highlight){
        double t=Math.min(1,Math.max(0,seconds/3)),remain=started&&t<1?Math.pow(1-t,2.2):0;
        double q=started&&seconds>=4&&seconds<6?(seconds-4)/2:0,lift=Math.pow(Math.sin(q*Math.PI),2),rock=Math.sin(q*Math.PI*3)*Math.sin(q*Math.PI);
        double ax=remain*25.13+rock*.045,ay=remain*37.7+rock*.055,az=remain*8.6+rock*.065;
        float scale=size*(float)(1+lift*.018),x=cx+(float)(rock*1.5),y=cy-(float)(lift*4+(remain>0?Math.abs(Math.sin(t*Math.PI*5))*(1-t)*12:0));
        double[][] points=Arrays.stream(vertices).map(v->rotate(v,ax,ay,az)).toArray(double[][]::new);
        List<Integer> order=new ArrayList<>();for(int i=0;i<faces.length;i++)order.add(i);order.sort(Comparator.comparingDouble(i->Arrays.stream(faces[i]).mapToDouble(j->points[j][2]).sum()));
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableDepthTest();RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var matrix=g.pose().last().pose();var buffer=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_COLOR);
        List<Integer> visible=new ArrayList<>();
        for(int i:order){int[] f=faces[i];double[] n=rotate(normals[i],ax,ay,az);if(dot(n,sub(new double[]{0,0,4},points[f[0]]))<=0)continue;visible.add(i);double brightness=Math.max(0,dot(n,unit(new double[]{-.55,.8,1})));int shade=17+(int)(brightness*32),color=0xFF000000|((shade+5)<<16)|((shade+13)<<8)|(shade+24);
            float[][] p=Arrays.stream(f).mapToObj(j->project(points[j],x,y,scale)).toArray(float[][]::new);
            for(float[] v:p)buffer.addVertex(matrix,v[0],v[1],0).setColor(color);
            for(int edge=0;edge<3;edge++)line(buffer,matrix,p[edge],p[(edge+1)%3],.65f,0xFFB39B67);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());RenderSystem.enableDepthTest();
        for(int i:visible){int[] f=faces[i];double[] n=rotate(normals[i],ax,ay,az),center=mul(add(add(points[f[0]],points[f[1]]),points[f[2]]),1d/3),up=unit(sub(points[f[0]],center)),right=unit(cross(up,n));double factor=Math.max(.11,Math.min(.18,.18-(faces.length-20)*(.05/34)));
            float[] p=project(center,x,y,scale),px=project(add(center,mul(right,factor)),x,y,scale),py=project(add(center,mul(up,factor)),x,y,scale);
            Matrix4f transform=new Matrix4f().m00((px[0]-p[0])/5).m01((px[1]-p[1])/5).m10(-(py[0]-p[0])/5).m11(-(py[1]-p[1])/5);
            String number=value==0?(i==0?"?":String.valueOf(i+1)):String.valueOf((i+value-1)%Math.max(1,sides)+1);
            g.pose().pushPose();g.pose().translate(p[0],p[1],5);g.pose().last().pose().mul(transform);g.drawString(font,number,-font.width(number)/2,-4,highlight&&i==0?0xFFFFE3A3:0xFFD7DCE0,true);g.pose().popPose();
        }
    }
    private static void line(BufferBuilder b,Matrix4f matrix,float[] a,float[] c,float thickness,int color){float dx=c[0]-a[0],dy=c[1]-a[1],len=(float)Math.hypot(dx,dy);if(len==0)return;float nx=-dy/len*thickness/2,ny=dx/len*thickness/2;float[][] v={{a[0]+nx,a[1]+ny},{a[0]-nx,a[1]-ny},{c[0]+nx,c[1]+ny},{c[0]-nx,c[1]-ny}};for(int i:new int[]{0,1,2,2,1,3})b.addVertex(matrix,v[i][0],v[i][1],.1f).setColor(color);}
    private static float[] project(double[] p,float x,float y,float s){return new float[]{x+(float)(p[0]*s*4/(4-p[2])),y-(float)(p[1]*s*4/(4-p[2]))};}
    private static double dot(double[] a,double[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
    private static double[] add(double[] a,double[] b){return new double[]{a[0]+b[0],a[1]+b[1],a[2]+b[2]};}
    private static double[] sub(double[] a,double[] b){return add(a,mul(b,-1));}
    private static double[] mul(double[] a,double n){return new double[]{a[0]*n,a[1]*n,a[2]*n};}
    private static double[] unit(double[] a){return mul(a,1/Math.sqrt(dot(a,a)));}
    private static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
    private static double[] rotate(double[] p,double x,double y,double z){double a=p[0],b=p[1]*Math.cos(x)-p[2]*Math.sin(x),c=p[1]*Math.sin(x)+p[2]*Math.cos(x),a2=a*Math.cos(y)+c*Math.sin(y),c2=-a*Math.sin(y)+c*Math.cos(y);return new double[]{a2*Math.cos(z)-b*Math.sin(z),a2*Math.sin(z)+b*Math.cos(z),c2};}
}
