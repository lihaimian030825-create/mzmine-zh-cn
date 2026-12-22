package zh;
import javafx.application.Platform;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.input.*;
import javafx.geometry.*;
import javafx.scene.text.Text;
import javafx.embed.swing.SwingFXUtils;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.util.*;
import javafx.event.Event;
public final class Probe{
 static void check(boolean b,String tag){System.out.println(tag+" "+(b?"PASS":"FAIL"));if(!b)throw new IllegalStateException(tag);}
 static void inspect(Node n, List<String> bag){
   if(n instanceof Text t) bag.add(t.getText());
   if(n instanceof Parent p)for(Node q:p.getChildrenUnmodifiable())inspect(q,bag);
 }
 static void hot(Scene s,KeyCode k){Event.fireEvent(s,new KeyEvent(KeyEvent.KEY_PRESSED,"","",k,false,true,true,false));}
 static void later(int ms,Runnable run){PauseTransition t=new PauseTransition(Duration.millis(ms));t.setOnFinished(e->{try{run.run();}catch(Throwable x){x.printStackTrace();System.exit(7);}});t.play();}
 public static void main(String[] args)throws Exception{
  ZhView.load();
  Platform.startup(()->{
   Stage g=new Stage();g.setTitle("中文测试");
   Menu m=new Menu("Project");m.getItems().addAll(new MenuItem("Open project"),new MenuItem("Save project"),new MenuItem("Close project"));
   MenuBar bar=new MenuBar(m,new Menu("Raw data methods"),new Menu("Feature list methods"),new Menu("Visualization"),new Menu("Tools"),new Menu("Users"),new Menu("Help"));
   Label a=new Label("Mass detection");Button ok=new Button("Apply");Button c=new Button("Cancel");CheckBox chk=new CheckBox("Show preview");
   TextField tx=new TextField("Feature lists");TextField txt=new TextField("3000.0");
   ListView<String> samples=new ListView<>();samples.getItems().addAll("Project","Apply","batch-A-001.mzML");samples.setPrefHeight(100);
   Label l=new Label("Noise level");Label b=new Label("Retention time");Label e=new Label("Minimum absolute height");
   Tab first=new Tab("MS data files",samples);TabPane pane=new TabPane(first,new Tab("Feature lists"),new Tab("Libraries"));pane.setPrefHeight(135);
   VBox box=new VBox(15,pane,a,new HBox(20,l,txt),new HBox(20,b,tx),e,chk,new HBox(10,ok,c));box.setPadding(new Insets(18));
   VBox root=new VBox(bar,box);root.setStyle("-fx-font-size:15px;-fx-font-family:'Microsoft YaHei';");
   Scene s=new Scene(root,850,475);g.setScene(s);
   g.setX(-5000);g.setY(-5000);g.show();ZhView.install();
   later(550,()->{
    List<String> st=new ArrayList<>();inspect(root,st);
    System.out.println("initial "+st);
    check(st.contains("项目")&&st.contains("应用")&&st.contains("特征表"),"menu_chinese");
    check("Project".equals(m.getText())&&"MS data files".equals(first.getText())&&"Apply".equals(ok.getText())&&"Noise level".equals(l.getText()),"control_strings_intact");
    check(st.contains("Project")&&st.contains("Apply")&&"Feature lists".equals(tx.getText())&&"3000.0".equals(txt.getText()),"user_data_untouched");
    try{ImageIO.write(SwingFXUtils.fromFXImage(root.snapshot(null,null),null),"png",Path.of("probe.png").toFile());}catch(Exception ex){throw new RuntimeException(ex);}
    hot(s,KeyCode.L);List<String> back=new ArrayList<>();inspect(root,back);check(!back.contains("项目")&&back.contains("Feature lists"),"english_shortcut");
    hot(s,KeyCode.L);a.setText("Preferences");m.show();
    later(560,()->{
      List<String> popup=new ArrayList<>();for(Window w:Window.getWindows())inspect(w.getScene().getRoot(),popup);
      System.out.println("after switch "+popup);check(popup.contains("打开项目"),"dropdown");check(popup.contains("首选项"),"reused_label");
      m.hide();hot(s,KeyCode.G);check(ZhView.glossary!=null&&ZhView.glossary.isShowing(),"glossary");
      ZhView.glossary.hide();g.close();System.out.println("done");System.exit(0);
    });
   });
  });
 }
}
