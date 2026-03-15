package com.esitec.views;

import com.esitec.dao.CoursDAO;
import com.esitec.dao.SeanceDAO;
import com.esitec.models.Seance;
import com.esitec.models.Utilisateur;
import com.esitec.utils.NotificationService;
import com.esitec.views.components.CalendrierPane;
import javafx.animation.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.List;

public class DashboardResponsableView {
    private static final String BG="#111111", WHITE="#ffffff", SIDEBAR="#4c1d95";
    private static final String BLUE="#1a56db", GREEN="#059669", ORANGE="#d97706", RED="#dc2626", TEXT="#f1f1f1", TEXT2="#9ca3af", BORDER="#2a2a2a";

    private Stage stage; private Utilisateur user;
    private SeanceDAO seanceDAO=new SeanceDAO(); private CoursDAO coursDAO=new CoursDAO();
    private StackPane content=new StackPane(); private Button btnActif=null;

    public DashboardResponsableView(Stage s, Utilisateur u){stage=s;user=u;}

    public void afficher(){
        BorderPane root=new BorderPane(); root.setStyle("-fx-background-color:"+BG+";");
        root.setLeft(sidebar()); root.setTop(topbar()); content.setStyle("-fx-background-color:"+BG+";"); root.setCenter(content);
        show(pageValidation());
        stage.setScene(new Scene(root,1260,790)); stage.setTitle("Responsable de Classe — ESITEC"); stage.show();
    }

    private HBox topbar(){
        HBox bar=new HBox(12); bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(0,24,0,24)); bar.setPrefHeight(62);
        bar.setStyle("-fx-background-color:"+WHITE+"; -fx-border-color:"+BORDER+"; -fx-border-width:0 0 1 0;");
        long nb=seanceDAO.getToutesSeances().stream().filter(s->"EN_ATTENTE".equals(s.getStatut())).count();
        Label badge=null;
        if(nb>0){badge=new Label(nb+" à valider");badge.setStyle("-fx-background-color:#1a1200; -fx-text-fill:#fbbf24; -fx-background-radius:8; -fx-padding:4 10; -fx-font-size:11; -fx-font-weight:bold;");}
        Region sp=new Region(); HBox.setHgrow(sp,Priority.ALWAYS);
        StackPane av=new StackPane(); av.setPrefSize(36,36); av.setStyle("-fx-background-color:"+SIDEBAR+"; -fx-background-radius:18;");
        Label ini=new Label(user.getPrenom().substring(0,1).toUpperCase()); ini.setFont(Font.font("Helvetica",FontWeight.BOLD,14)); ini.setTextFill(Color.WHITE); av.getChildren().add(ini);
        VBox ui=new VBox(1);
        Label un=new Label(user.getNomComplet()); un.setFont(Font.font("Helvetica",FontWeight.BOLD,13)); un.setTextFill(Color.web(TEXT));
        Label ur=new Label("Responsable de Classe"); ur.setFont(Font.font("Helvetica",11)); ur.setTextFill(Color.web(TEXT2)); ui.getChildren().addAll(un,ur);
        Button bd=new Button("Déconnexion"); bd.setStyle("-fx-background-color:#1a0a0a; -fx-text-fill:#dc2626; -fx-border-color:#7f1d1d; -fx-border-radius:8; -fx-background-radius:8; -fx-cursor:hand; -fx-padding:7 14;");
        bd.setOnAction(e->new LoginView(stage).afficher());
        if(badge!=null) bar.getChildren().addAll(badge,sp); else bar.getChildren().add(sp);
        bar.getChildren().addAll(av,ui,bd); return bar;
    }

    private VBox sidebar(){
        VBox sb=new VBox(4); sb.setPrefWidth(220); sb.setPadding(new Insets(0,0,20,0)); sb.setStyle("-fx-background-color:"+SIDEBAR+";");
        HBox lr=new HBox(10); lr.setAlignment(Pos.CENTER_LEFT); lr.setPadding(new Insets(20,16,20,16)); lr.setStyle("-fx-border-color:rgba(255,255,255,0.1); -fx-border-width:0 0 1 0;");
        StackPane sq=new StackPane(); sq.setPrefSize(32,32); sq.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:8;");
        try { javafx.scene.image.Image li=new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png"),28,28,true,true); javafx.scene.image.ImageView lv=new javafx.scene.image.ImageView(li); sq.getChildren().add(lv); } catch(Exception ex) { Label sl=new Label("R"); sl.setFont(Font.font("Helvetica",FontWeight.BOLD,16)); sl.setTextFill(Color.web(SIDEBAR)); sq.getChildren().add(sl); }
        VBox lt=new VBox(1); Label ln=new Label("Responsable"); ln.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); ln.setTextFill(Color.WHITE);
        Label ls=new Label("ESITEC"); ls.setFont(Font.font("Helvetica",10)); ls.setTextFill(Color.web("rgba(255,255,255,0.5)")); lt.getChildren().addAll(ln,ls); lr.getChildren().addAll(sq,lt);
        Label sec=new Label("NAVIGATION"); sec.setFont(Font.font("Helvetica",FontWeight.BOLD,10)); sec.setTextFill(Color.web("rgba(255,255,255,0.35)")); sec.setPadding(new Insets(18,16,8,16));
        Button[] btns={sBtn("✅","Validation"),sBtn("📋","Cahier de texte"),sBtn("📅","Calendrier")};
        setActif(btns[0]);
        btns[0].setOnAction(e->{setActif(btns[0]);show(pageValidation());});
        btns[1].setOnAction(e->{setActif(btns[1]);show(pageCahier());});
        btns[2].setOnAction(e->{setActif(btns[2]);ScrollPane sp=new ScrollPane(new CalendrierPane(0,null));sp.setFitToWidth(true);sp.setStyle("-fx-background-color:transparent;");show(sp);});
        sb.getChildren().add(lr); sb.getChildren().add(sec); for(Button b:btns)sb.getChildren().add(b); return sb;
    }

    private Button sBtn(String i,String l){Button b=new Button(i+"   "+l);b.setMaxWidth(Double.MAX_VALUE);b.setAlignment(Pos.CENTER_LEFT);b.setFont(Font.font("Helvetica",13));b.setStyle(sOff());b.setOnMouseEntered(e->{if(b!=btnActif)b.setStyle(sHov());});b.setOnMouseExited(e->{if(b!=btnActif)b.setStyle(sOff());});return b;}
    private void setActif(Button b){if(btnActif!=null)btnActif.setStyle(sOff());btnActif=b;b.setStyle(sOn());}
    private String sOn(){return "-fx-background-color:rgba(255,255,255,0.15); -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:11 16; -fx-background-radius:0; -fx-cursor:hand; -fx-border-color:#ffffff; -fx-border-width:0 0 0 3;";}
    private String sOff(){return "-fx-background-color:transparent; -fx-text-fill:rgba(255,255,255,0.6); -fx-padding:11 16; -fx-background-radius:0; -fx-cursor:hand;";}
    private String sHov(){return "-fx-background-color:rgba(255,255,255,0.07); -fx-text-fill:rgba(255,255,255,0.9); -fx-padding:11 16; -fx-background-radius:0; -fx-cursor:hand;";}
    private void show(Node p){FadeTransition ft=new FadeTransition(Duration.millis(180),p);ft.setFromValue(0);ft.setToValue(1);content.getChildren().setAll(p);ft.play();}

    private VBox pageValidation(){
        VBox box=page("✅  Validation des séances");
        List<String> classes=coursDAO.getClasses();
        HBox filtres=new HBox(12); filtres.setAlignment(Pos.CENTER_LEFT);
        Label lc=new Label("Classe :"); lc.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lc.setTextFill(Color.web(TEXT));
        ComboBox<String> cb=new ComboBox<>(FXCollections.observableArrayList(classes));
        cb.setStyle("-fx-background-color:#1a1a1a; -fx-border-color:"+BORDER+"; -fx-border-radius:9; -fx-background-radius:9;");
        if(!classes.isEmpty())cb.setValue(classes.get(0));
        Button bf=btn("↻ Charger",BLUE); filtres.getChildren().addAll(lc,cb,bf);

        TableView<Seance> t=tbl();
        t.getColumns().addAll(col("Date","date",110),col("Cours","nomCours",160),col("Heure","heure",90),col("Durée","duree",90),col("Contenu","contenu",260));
        t.setRowFactory(tv->new TableRow<>(){@Override protected void updateItem(Seance x,boolean e){super.updateItem(x,e);if(x==null||e)setStyle("");else setStyle("-fx-background-color:#1a1500;");}});
        ObservableList<Seance> data=FXCollections.observableArrayList();
        if(!classes.isEmpty())data.setAll(seanceDAO.getSeancesClasse(classes.get(0)).stream().filter(s->"EN_ATTENTE".equals(s.getStatut())).toList());
        t.setItems(data);
        bf.setOnAction(e->{if(cb.getValue()!=null)data.setAll(seanceDAO.getSeancesClasse(cb.getValue()).stream().filter(s->"EN_ATTENTE".equals(s.getStatut())).toList());});
        VBox.setVgrow(t,Priority.ALWAYS);

        HBox acts=new HBox(12);
        Button bv=btn("✓ Valider",GREEN), br=btn("✕ Rejeter",RED), bt2=btn("✓ Tout valider","#065f46");
        bv.setOnAction(e->{Seance s=t.getSelectionModel().getSelectedItem();if(s!=null){seanceDAO.changerStatut(s.getId(),Seance.STATUT_VALIDE,null);bf.fire();NotificationService.succes(stage,"Séance validée !");}else NotificationService.avertissement(stage,"Sélectionnez une séance.");});
        br.setOnAction(e->{Seance s=t.getSelectionModel().getSelectedItem();if(s!=null){TextInputDialog d=new TextInputDialog();d.setTitle("Motif de rejet");d.setHeaderText("Commentaire :");d.setContentText("Motif :");d.showAndWait().ifPresent(c->{seanceDAO.changerStatut(s.getId(),Seance.STATUT_REJETE,c);bf.fire();NotificationService.info(stage,"Séance rejetée.");});}else NotificationService.avertissement(stage,"Sélectionnez une séance.");});
        bt2.setOnAction(e->{if(data.isEmpty())return;Alert a=new Alert(Alert.AlertType.CONFIRMATION,"Valider "+data.size()+" séance(s) ?",ButtonType.YES,ButtonType.NO);if(a.showAndWait().orElse(ButtonType.NO)==ButtonType.YES){data.forEach(s->seanceDAO.changerStatut(s.getId(),Seance.STATUT_VALIDE,null));bf.fire();NotificationService.succes(stage,data.size()+" validées !");}});
        acts.getChildren().addAll(bv,br,bt2);
        box.getChildren().addAll(filtres,acts,t); return box;
    }

    private VBox pageCahier(){
        VBox box=page("📋  Cahier de texte");
        List<String> classes=coursDAO.getClasses();
        HBox filtres=new HBox(12); filtres.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> cb=new ComboBox<>(FXCollections.observableArrayList(classes));
        cb.setStyle("-fx-background-color:#1a1a1a; -fx-border-color:"+BORDER+"; -fx-border-radius:9; -fx-background-radius:9;");
        if(!classes.isEmpty())cb.setValue(classes.get(0));
        Button bf=btn("↻ Filtrer",BLUE); filtres.getChildren().addAll(new Label("Classe :") {{ setFont(Font.font("Helvetica",FontWeight.BOLD,12)); setTextFill(Color.web(TEXT)); }},cb,bf);
        TableView<Seance> t=tbl();
        t.getColumns().addAll(col("Date","date",110),col("Cours","nomCours",160),col("Heure","heure",90),col("Durée","duree",80),col("Contenu","contenu",230),col("Statut","statut",110));
        t.setRowFactory(tv->new TableRow<>(){@Override protected void updateItem(Seance x,boolean e){super.updateItem(x,e);if(x==null||e)setStyle("");else setStyle(switch(x.getStatut()){case "VALIDE"->"-fx-background-color:#0a1a0f;"; case "REJETE"->"-fx-background-color:#1a0a0a;"; default->"-fx-background-color:#1a1500;";});}});
        ObservableList<Seance> data=FXCollections.observableArrayList();
        if(!classes.isEmpty())data.setAll(seanceDAO.getSeancesClasse(classes.get(0)));
        t.setItems(data); bf.setOnAction(e->{if(cb.getValue()!=null)data.setAll(seanceDAO.getSeancesClasse(cb.getValue()));});
        VBox.setVgrow(t,Priority.ALWAYS); box.getChildren().addAll(filtres,t); return box;
    }

    private VBox page(String t){VBox b=new VBox(20);b.setPadding(new Insets(32));b.setStyle("-fx-background-color:"+BG+";");Label l=new Label(t);l.setFont(Font.font("Helvetica",FontWeight.BOLD,22));l.setTextFill(Color.web(TEXT));b.getChildren().add(l);VBox.setVgrow(b,Priority.ALWAYS);return b;}
    private <T> TableView<T> tbl(){TableView<T> t=new TableView<>();t.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:14; -fx-border-color:"+BORDER+"; -fx-border-radius:14;");return t;}
    private <T> TableColumn<T,String> col(String t,String p,double w){TableColumn<T,String> c=new TableColumn<>(t);c.setCellValueFactory(new PropertyValueFactory<>(p));c.setPrefWidth(w);return c;}
    private Button btn(String l,String c){Button b=new Button(l);b.setStyle("-fx-background-color:"+c+"; -fx-text-fill:white; -fx-cursor:hand; -fx-padding:9 18; -fx-background-radius:9; -fx-font-size:12; -fx-font-weight:bold;");b.setOnMouseEntered(e->b.setOpacity(0.88));b.setOnMouseExited(e->b.setOpacity(1.0));return b;}
}
