package zh;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.*;
import javafx.util.Duration;

/** Local rendering companion. No file, measurement, project or account APIs. */
public final class ZhView {
  static final Map<String,String> labels=new LinkedHashMap<>();
  static final Map<String,String> index=new HashMap<>();
  static final Object SKIN_KEY=new Object(), SEEN=new Object();
  static boolean active=true;
  static Timeline ticker;
  static Stage glossary;
  static int hits;
  static final java.util.regex.Pattern spaces=java.util.regex.Pattern.compile("\\s+");
  static String norm(String s){return spaces.matcher(s.trim().replace('\u00a0',' ').replace("…","...")).replaceAll(" ").toLowerCase(Locale.ROOT);}
  static void load() throws Exception {
    try(var br=new BufferedReader(new InputStreamReader(ZhView.class.getResourceAsStream("/zh.tsv"),StandardCharsets.UTF_8))){
      String s;
      while((s=br.readLine())!=null){
        int i=s.indexOf('\t');if(i<1)continue;
        String key=s.substring(0,i),v=s.substring(i+1);
        labels.put(key,v);index.put(norm(key),v);
      }
    }
  }
  static String translate(String s) {
    if(s==null||s.isBlank()||s.length()>190)return null;
    String key=norm(s);
    String ans=index.get(key); if(ans!=null)return ans;
    if(key.endsWith("...")){ans=index.get(key.substring(0,key.length()-3).strip());if(ans!=null)return ans+"…";}
    if(key.endsWith(":")){ans=index.get(key.substring(0,key.length()-1).strip());if(ans!=null)return ans+"：";}
    if(key.endsWith(" *")){ans=index.get(key.substring(0,key.length()-2).strip());if(ans!=null)return ans+" *";}
    return null;
  }
  static class Memo {
    final String old,source,translation;
    Memo(String old,String source,String translation){
      this.old=old;this.source=source;this.translation=translation;
    }
  }
  // The only text mutations are on skin drawing nodes, never the originating controls.
  static void paint(Text t) {
    if(!(t.getParent() instanceof Labeled owner)||owner instanceof Cell<?>||t.textProperty().isBound())return;
    if(!t.getClass().getName().equals("com.sun.javafx.scene.control.LabeledText"))return;
    String orig=owner.getText();
    if(orig==null || orig.isEmpty())return;
    String shown=t.getText();
    if(shown==null||shown.isEmpty())return;
    Memo m=t.hasProperties()?(Memo)t.getProperties().get(SKIN_KEY):null;
    if(m!=null){
      if(m.translation.equals(shown)){
        if(active&&m.source.equals(orig))return;
        if(m.source.equals(orig))t.setText(m.old);
        else t.setText(orig);
        shown=t.getText();
      }
      t.getProperties().remove(SKIN_KEY);
    }
    if(!active || orig.length()>190)return;
    String zh=translate(orig);
    if(zh==null||zh.equals(shown))return;
    if(!orig.equals(shown)&& !shown.endsWith("...")&&!shown.endsWith("…")&&!orig.replace("_","").equals(shown)&&!norm(orig).equals(norm(shown)))return;
    t.getProperties().put(SKIN_KEY,new Memo(shown,orig,zh));
    t.setText(zh);
    hits++;
  }
  static void visit(Node n,boolean force) {
    if(n==null||(!force&&!n.isVisible()))return;
    if(n instanceof Text t){paint(t);return;}
    if(n instanceof TextInputControl||n instanceof Cell<?>||n instanceof ComboBoxBase<?>||n instanceof ChoiceBox<?>||n instanceof ListView<?>||n instanceof TreeView<?>||n instanceof PasswordField)return;
    if(n instanceof Parent p)for(Node q:p.getChildrenUnmodifiable())visit(q,force);
  }
  static void refresh(boolean force){
    for(Window w:List.copyOf(Window.getWindows())){
      if(w==glossary||!w.isShowing()||w.getScene()==null)continue;
      Scene s=w.getScene();
      if(s.getProperties().putIfAbsent(SEEN,Boolean.TRUE)==null) {
        s.addEventFilter(KeyEvent.KEY_PRESSED,e->{
          if(!e.isControlDown()||!e.isAltDown()||e.isShiftDown())return;
          if(e.getCode()==KeyCode.L){e.consume();active=!active;refresh(true);}
          if(e.getCode()==KeyCode.G){e.consume();showGlossary();}
        });
      }
      try { visit(s.getRoot(),force); } catch(RuntimeException ex) { /* next render cycle retries */ }
    }
  }
  static void showGlossary(){
    if(glossary!=null){glossary.show();glossary.toFront();return;}
    Stage g=new Stage();glossary=g;
    TextField f=new TextField();
    f.setPromptText("输入英文或中文查找，如 peak、对齐、定量");
    Label h=new Label("质谱术语速查  ·  "+labels.size()+" 条"); h.setStyle("-fx-font-size:19px;-fx-font-weight:bold;");
    ListView<String> lv=new ListView<>();
    Label hint=new Label("Ctrl + Alt + L  切换中英文     ·     Ctrl + Alt + G  打开本表");
    Runnable update=()->{
      String q=norm(f.getText());List<String> l=new ArrayList<>();
      labels.forEach((en,zh)->{if(norm(en).contains(q)||zh.contains(q))l.add(zh+"     /     "+en);});
      lv.getItems().setAll(l);
    };
    f.textProperty().addListener((a,b,c)->update.run());update.run();
    VBox root=new VBox(11,h,f,lv,hint);root.setPadding(new Insets(18));VBox.setVgrow(lv,Priority.ALWAYS);
    root.setStyle("-fx-font-family:'Microsoft YaHei';-fx-font-size:14px");
    g.setTitle("质谱术语速查  |  mzmine 中文辅助");g.setScene(new Scene(root,660,545));
    g.show();f.requestFocus();
  }
  static void install(){
    refresh(false);
    ticker=new Timeline(new KeyFrame(Duration.millis(240),e->refresh(false)));
    ticker.setCycleCount(Animation.INDEFINITE);ticker.play();
  }
  public static void main(String[] args)throws Throwable{
    try {
      load();
      Thread monitor = new Thread(()->{
        for(int tries=0;tries<1200;tries++) {
          try {Platform.runLater(ZhView::install);return;}
          catch(IllegalStateException notReady){try{Thread.sleep(100);}catch(InterruptedException e){return;}}
        }
      },"Chinese display helper");monitor.setDaemon(true);monitor.start();
    } catch(Exception ex){System.err.println("Chinese UI helper unavailable, continuing in original language.");}
    try {Class.forName("io.mzio.mzminepro.MZmineProCore").getMethod("main",String[].class).invoke(null,(Object)args);}
    catch(InvocationTargetException ex){throw ex.getCause();}
  }
}
