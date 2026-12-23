import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Image;
import java.util.Base64;
public class Icon {
 public static void main(String[] args)throws Exception{
  byte[] bytes=Base64.getMimeDecoder().decode(Files.readString(Path.of("artwork/icon.b64")));
  BufferedImage art=ImageIO.read(new ByteArrayInputStream(bytes));
  System.out.println("source: "+art.getWidth()+" x "+art.getHeight());
  if(art.getWidth()!=art.getHeight())throw new IOException("Art is not square");
  for(int n:new int[]{256,64,32}){
    BufferedImage icon=new BufferedImage(n,n,BufferedImage.TYPE_INT_ARGB);
    var g=icon.createGraphics();
    g.drawImage(art.getScaledInstance(n,n,Image.SCALE_AREA_AVERAGING),0,0,null);
    g.dispose();
    ImageIO.write(icon,"png",new File(n==256?"resources/assets/ghast_thruster/icon.png":"artwork/check"+n+".png"));
  }
 }
}
