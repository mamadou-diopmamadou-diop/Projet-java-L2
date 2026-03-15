package com.esitec.views;

import com.esitec.dao.CoursDAO;
import com.esitec.dao.SeanceDAO;
import com.esitec.models.Cours;
import com.esitec.models.Seance;
import com.esitec.models.Utilisateur;
import com.esitec.utils.ExcelGenerator;
import com.esitec.utils.NotificationService;
import com.esitec.utils.PdfGenerator;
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
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class DashboardEnseignantView {
    private static final String BG="#111111", WHITE="#ffffff", SIDEBAR="#064e3b";
    private static final String BLUE="#1a56db", GREEN="#059669", ORANGE="#d97706", RED="#dc2626", TEXT="#f1f1f1", TEXT2="#9ca3af", BORDER="#2a2a2a";

    private Stage stage; private Utilisateur user;
    private CoursDAO coursDAO=new CoursDAO(); private SeanceDAO seanceDAO=new SeanceDAO();
    private StackPane content=new StackPane(); private Button btnActif=null;

    public DashboardEnseignantView(Stage s, Utilisateur u){stage=s;user=u;}

    public void afficher(){
        BorderPane root=new BorderPane(); root.setStyle("-fx-background-color:"+BG+";");
        root.setLeft(sidebar()); root.setTop(topbar()); content.setStyle("-fx-background-color:"+BG+";"); root.setCenter(content);
        show(pageAccueil());
        stage.setScene(new Scene(root,1260,790)); stage.setTitle("Enseignant — ESITEC"); stage.show();
    }

    private HBox topbar(){
        HBox bar=new HBox(12); bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(0,24,0,24)); bar.setPrefHeight(62);
        bar.setStyle("-fx-background-color:"+WHITE+"; -fx-border-color:"+BORDER+"; -fx-border-width:0 0 1 0;");
        Region sp=new Region(); HBox.setHgrow(sp,Priority.ALWAYS);
        StackPane av=new StackPane(); av.setPrefSize(36,36); av.setStyle("-fx-background-color:"+GREEN+"; -fx-background-radius:18;");
        Label ini=new Label(user.getPrenom().substring(0,1).toUpperCase()); ini.setFont(Font.font("Helvetica",FontWeight.BOLD,14)); ini.setTextFill(Color.WHITE); av.getChildren().add(ini);
        VBox ui=new VBox(1);
        Label un=new Label(user.getNomComplet()); un.setFont(Font.font("Helvetica",FontWeight.BOLD,13)); un.setTextFill(Color.web(TEXT));
        Label ur=new Label("Enseignant"); ur.setFont(Font.font("Helvetica",11)); ur.setTextFill(Color.web(TEXT2));
        ui.getChildren().addAll(un,ur);
        Button bd=new Button("Déconnexion"); bd.setStyle("-fx-background-color:#1a0a0a; -fx-text-fill:#dc2626; -fx-border-color:#7f1d1d; -fx-border-radius:8; -fx-background-radius:8; -fx-cursor:hand; -fx-padding:7 14;");
        bd.setOnAction(e->new LoginView(stage).afficher());
        bar.getChildren().addAll(sp,av,ui,bd); return bar;
    }

    private VBox sidebar(){
        VBox sb=new VBox(4); sb.setPrefWidth(220); sb.setPadding(new Insets(0,0,20,0)); sb.setStyle("-fx-background-color:"+SIDEBAR+";");
        HBox lr=new HBox(10); lr.setAlignment(Pos.CENTER_LEFT); lr.setPadding(new Insets(20,16,20,16));
        lr.setStyle("-fx-border-color:rgba(255,255,255,0.1); -fx-border-width:0 0 1 0;");
        StackPane sq=new StackPane(); sq.setPrefSize(32,32); sq.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:8;");
        try { javafx.scene.image.Image li=new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png"),28,28,true,true); javafx.scene.image.ImageView lv=new javafx.scene.image.ImageView(li); sq.getChildren().add(lv); } catch(Exception ex) { Label sl=new Label("E"); sl.setFont(Font.font("Helvetica",FontWeight.BOLD,16)); sl.setTextFill(Color.web(SIDEBAR)); sq.getChildren().add(sl); }
        VBox lt=new VBox(1); Label ln=new Label("Enseignant"); ln.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); ln.setTextFill(Color.WHITE);
        Label ls=new Label("ESITEC"); ls.setFont(Font.font("Helvetica",10)); ls.setTextFill(Color.web("rgba(255,255,255,0.5)")); lt.getChildren().addAll(ln,ls); lr.getChildren().addAll(sq,lt);
        Label sec=new Label("NAVIGATION"); sec.setFont(Font.font("Helvetica",FontWeight.BOLD,10)); sec.setTextFill(Color.web("rgba(255,255,255,0.35)")); sec.setPadding(new Insets(18,16,8,16));
        Button[] btns={sBtn("🏠","Accueil"),sBtn("📚","Mes cours"),sBtn("📋","Mes séances"),sBtn("📅","Calendrier"),sBtn("📄","Export")};
        setActif(btns[0]);
        btns[0].setOnAction(e->{setActif(btns[0]);show(pageAccueil());});
        btns[1].setOnAction(e->{setActif(btns[1]);show(pageCours());});
        btns[2].setOnAction(e->{setActif(btns[2]);show(pageSeances());});
        btns[3].setOnAction(e->{setActif(btns[3]);ScrollPane sp=new ScrollPane(new CalendrierPane(user.getId(),null));sp.setFitToWidth(true);sp.setStyle("-fx-background-color:transparent;");show(sp);});
        btns[4].setOnAction(e->{setActif(btns[4]);show(pageExport());});
        sb.getChildren().add(lr); sb.getChildren().add(sec); for(Button b:btns)sb.getChildren().add(b); return sb;
    }

    private Button sBtn(String i,String l){Button b=new Button(i+"   "+l);b.setMaxWidth(Double.MAX_VALUE);b.setAlignment(Pos.CENTER_LEFT);b.setFont(Font.font("Helvetica",13));b.setStyle(sOff());b.setOnMouseEntered(e->{if(b!=btnActif)b.setStyle(sHov());});b.setOnMouseExited(e->{if(b!=btnActif)b.setStyle(sOff());});return b;}
    private void setActif(Button b){if(btnActif!=null)btnActif.setStyle(sOff());btnActif=b;b.setStyle(sOn());}
    private String sOn(){return "-fx-background-color:rgba(255,255,255,0.15); -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:11 16; -fx-background-radius:0; -fx-cursor:hand; -fx-border-color:#ffffff; -fx-border-width:0 0 0 3;";}
    private String sOff(){return "-fx-background-color:transparent; -fx-text-fill:rgba(255,255,255,0.6); -fx-padding:11 16; -fx-background-radius:0; -fx-cursor:hand;";}
    private String sHov(){return "-fx-background-color:rgba(255,255,255,0.07); -fx-text-fill:rgba(255,255,255,0.9); -fx-padding:11 16; -fx-background-radius:0; -fx-cursor:hand;";}
    private void show(Node p){FadeTransition ft=new FadeTransition(Duration.millis(180),p);ft.setFromValue(0);ft.setToValue(1);content.getChildren().setAll(p);ft.play();}

    private ScrollPane pageAccueil(){
        VBox box=new VBox(24); box.setPadding(new Insets(32)); box.setStyle("-fx-background-color:"+BG+";");
        Label t=new Label("Bonjour, "+user.getPrenom()+" 👋"); t.setFont(Font.font("Helvetica",FontWeight.BOLD,26)); t.setTextFill(Color.web(TEXT));
        Label s=new Label("Votre espace enseignant ESITEC."); s.setFont(Font.font("Helvetica",14)); s.setTextFill(Color.web(TEXT2));
        List<Seance> mes=seanceDAO.getSeancesEnseignant(user.getId());
        long nv=mes.stream().filter(x->"VALIDE".equals(x.getStatut())).count();
        long na=mes.stream().filter(x->"EN_ATTENTE".equals(x.getStatut())).count();
        long nr=mes.stream().filter(x->"REJETE".equals(x.getStatut())).count();
        int h=mes.stream().filter(x->"VALIDE".equals(x.getStatut())).mapToInt(Seance::getDuree).sum()/60;
        GridPane g=new GridPane(); g.setHgap(16); g.setVgap(16);
        g.add(kpi("Cours assignés",""+coursDAO.getCoursEnseignant(user.getId()).size(),"📚",BLUE,"actifs"),0,0);
        g.add(kpi("Séances validées",""+nv,"✅",GREEN,"séances"),1,0);
        g.add(kpi("En attente",""+na,"⏳",ORANGE,"à valider"),0,1);
        g.add(kpi("Heures validées",h+"h","⏱","#7c3aed","enseignées"),1,1);
        for(int i=0;i<2;i++){GridPane.setHgrow(g.getChildren().get(i),Priority.ALWAYS);}

        // Dernières séances
        VBox dc=cardW("📋  Mes dernières séances");
        mes.stream().limit(6).forEach(x->{
            HBox row=new HBox(14); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(10,14,10,14));
            row.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:10;");
            String col=switch(x.getStatut()){case "VALIDE"->GREEN; case "REJETE"->RED; default->ORANGE;};
            Label ld=new Label(x.getDate().toString()); ld.setMinWidth(100); ld.setTextFill(Color.web(TEXT2)); ld.setFont(Font.font("Helvetica",12));
            Label lc=new Label(x.getNomCours()); lc.setMinWidth(160); lc.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lc.setTextFill(Color.web(TEXT));
            StackPane badge=new StackPane(); badge.setStyle("-fx-background-color:"+col+"22; -fx-background-radius:6; -fx-padding:3 10;");
            Label ls2=new Label(x.getStatut()); ls2.setFont(Font.font("Helvetica",FontWeight.BOLD,10)); ls2.setTextFill(Color.web(col));
            badge.getChildren().add(ls2); row.getChildren().addAll(ld,lc,badge); dc.getChildren().add(row);
        });
        if(mes.isEmpty()){Label lv=new Label("Aucune séance. Ajoutez votre première séance !"); lv.setTextFill(Color.web(TEXT2)); dc.getChildren().add(lv);}
        box.getChildren().addAll(t,s,g,dc);
        ScrollPane sp=new ScrollPane(box); sp.setFitToWidth(true); sp.setStyle("-fx-background-color:transparent; -fx-background:transparent;"); return sp;
    }

    private VBox pageCours(){
        VBox box=page("📚  Mes cours assignés");
        TableView<Cours> t=tbl(); t.getColumns().addAll(col("Matière","matiere",200),col("Classe","classe",180),col("Volume (h)","volumeHoraire",150));
        t.setItems(FXCollections.observableArrayList(coursDAO.getCoursEnseignant(user.getId())));
        box.getChildren().add(t); VBox.setVgrow(t,Priority.ALWAYS); return box;
    }

    private VBox pageSeances(){
        VBox box=page("📋  Mes séances");
        TableView<Seance> t=tbl();
        t.getColumns().addAll(col("Date","date",110),col("Cours","nomCours",160),col("Heure","heure",90),col("Durée","duree",90),col("Contenu","contenu",230),col("Statut","statut",110),col("Commentaire","commentaireRejet",180));
        t.setRowFactory(tv->new TableRow<>(){@Override protected void updateItem(Seance x,boolean e){super.updateItem(x,e);if(x==null||e)setStyle("");else setStyle(switch(x.getStatut()){case "VALIDE"->"-fx-background-color:#0a1a0f;"; case "REJETE"->"-fx-background-color:#1a0a0a;"; default->"-fx-background-color:#1a1500;";});}});
        ObservableList<Seance> data=FXCollections.observableArrayList(seanceDAO.getSeancesEnseignant(user.getId())); t.setItems(data);
        VBox.setVgrow(t,Priority.ALWAYS);
        HBox acts=new HBox(10);
        Button b1=btn("+ Ajouter séance",BLUE), b2=btn("✏ Modifier",ORANGE), b3=btn("↻ Rafraîchir",GREEN);
        b1.setOnAction(e->dialogSeance(null,data)); b2.setOnAction(e->{Seance s=t.getSelectionModel().getSelectedItem();if(s!=null){if(!s.isModifiable())NotificationService.avertissement(stage,"Séance déjà validée.");else dialogSeance(s,data);}});
        b3.setOnAction(e->data.setAll(seanceDAO.getSeancesEnseignant(user.getId())));
        acts.getChildren().addAll(b1,b2,b3); box.getChildren().addAll(acts,t); return box;
    }

    private VBox pageExport(){
        VBox box=page("📄  Export — Fiche de suivi");
        VBox c=new VBox(20); c.setPadding(new Insets(28)); c.setMaxWidth(520);
        c.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:14; -fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),20,0,0,4);");
        ComboBox<Cours> cb=new ComboBox<>(FXCollections.observableArrayList(coursDAO.getCoursEnseignant(user.getId())));
        cb.setPromptText("Choisir un cours..."); cb.setPrefWidth(360);
        Button bp=btn("📄 PDF",BLUE), be=btn("📊 Excel",GREEN);
        bp.setOnAction(e->exp(cb.getValue(),true)); be.setOnAction(e->exp(cb.getValue(),false));
        c.getChildren().addAll(new Label("Cours :") {{ setFont(Font.font("Helvetica",FontWeight.BOLD,12)); setTextFill(Color.web(TEXT)); }}, cb, new HBox(12,bp,be));
        box.getChildren().add(c); return box;
    }

    private void exp(Cours c,boolean pdf){if(c==null){NotificationService.avertissement(stage,"Sélectionnez un cours.");return;}List<Seance> s=seanceDAO.getSeancesEnseignant(user.getId()).stream().filter(x->x.getCoursId()==c.getId()).toList();FileChooser fc=new FileChooser();fc.setInitialFileName("fiche_"+c.getMatiere().replaceAll(" ","_")+(pdf?".pdf":".xlsx"));fc.getExtensionFilters().add(pdf?new FileChooser.ExtensionFilter("PDF","*.pdf"):new FileChooser.ExtensionFilter("Excel","*.xlsx"));File f=fc.showSaveDialog(stage);if(f!=null){boolean ok=pdf?PdfGenerator.genererFicheSuivi(c,s,user.getNomComplet(),f.getAbsolutePath()):ExcelGenerator.genererFicheSuivi(c,s,user.getNomComplet(),f.getAbsolutePath());if(ok)NotificationService.succes(stage,"Généré !");else NotificationService.erreur(stage,"Erreur.");}}

    private void dialogSeance(Seance ex,ObservableList<Seance> data){
        boolean m=ex!=null; Dialog<Seance> d=new Dialog<>(); d.setTitle(m?"Modifier séance":"Ajouter séance");
        ButtonType bs=new ButtonType("Sauvegarder",ButtonBar.ButtonData.OK_DONE); d.getDialogPane().getButtonTypes().addAll(bs,ButtonType.CANCEL);
        GridPane g=new GridPane(); g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(20));
        ComboBox<Cours> cc=new ComboBox<>(FXCollections.observableArrayList(coursDAO.getCoursEnseignant(user.getId())));
        DatePicker dp=new DatePicker(LocalDate.now()); TextField th=new TextField("08:00"); Spinner<Integer> sd=new Spinner<>(15,480,90,15);
        TextArea tc=new TextArea(); tc.setPrefRowCount(3); tc.setPromptText("Contenu...");
        TextArea to=new TextArea(); to.setPrefRowCount(2); to.setPromptText("Observations...");
        if(m){coursDAO.getCoursEnseignant(user.getId()).stream().filter(c->c.getId()==ex.getCoursId()).findFirst().ifPresent(cc::setValue);dp.setValue(ex.getDate());th.setText(ex.getHeure().toString());sd.getValueFactory().setValue(ex.getDuree());tc.setText(ex.getContenu());to.setText(ex.getObservations()!=null?ex.getObservations():"");}
        g.add(new Label("Cours:"),0,0);g.add(cc,1,0);g.add(new Label("Date:"),0,1);g.add(dp,1,1);g.add(new Label("Heure:"),0,2);g.add(th,1,2);g.add(new Label("Durée(min):"),0,3);g.add(sd,1,3);g.add(new Label("Contenu:"),0,4);g.add(tc,1,4);g.add(new Label("Observations:"),0,5);g.add(to,1,5);
        d.getDialogPane().setContent(g); d.getDialogPane().setPrefWidth(480);
        d.setResultConverter(bt->{if(bt==bs&&cc.getValue()!=null){try{LocalTime h=LocalTime.parse(th.getText());Seance s=new Seance(cc.getValue().getId(),dp.getValue(),h,sd.getValue(),tc.getText(),to.getText(),user.getId());if(m)s.setId(ex.getId());return s;}catch(Exception e){NotificationService.erreur(stage,"Heure invalide (HH:MM).");}}return null;});
        d.showAndWait().ifPresent(s->{boolean ok=m?seanceDAO.modifier(s):seanceDAO.ajouter(s);if(ok){data.setAll(seanceDAO.getSeancesEnseignant(user.getId()));NotificationService.succes(stage,m?"Modifiée !":"Ajoutée !");}else NotificationService.erreur(stage,"Erreur.");});
    }

    private VBox page(String t){VBox b=new VBox(20);b.setPadding(new Insets(32));b.setStyle("-fx-background-color:"+BG+";");Label l=new Label(t);l.setFont(Font.font("Helvetica",FontWeight.BOLD,22));l.setTextFill(Color.web(TEXT));b.getChildren().add(l);VBox.setVgrow(b,Priority.ALWAYS);return b;}
    private VBox cardW(String titre){VBox c=new VBox(12);c.setPadding(new Insets(22,24,22,24));c.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:14; -fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),20,0,0,4);");Label l=new Label(titre);l.setFont(Font.font("Helvetica",FontWeight.BOLD,15));l.setTextFill(Color.web(TEXT));c.getChildren().add(l);return c;}
    private VBox kpi(String label,String val,String ico,String col,String hint){VBox c=new VBox(6);c.setPadding(new Insets(20,22,20,22));c.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:14; -fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),20,0,0,4);");HBox top=new HBox();top.setAlignment(Pos.CENTER_LEFT);Label il=new Label(ico);il.setFont(Font.font(18));Region sp=new Region();HBox.setHgrow(sp,Priority.ALWAYS);Label hl=new Label(hint);hl.setFont(Font.font("Helvetica",10));hl.setTextFill(Color.web(col));hl.setStyle("-fx-background-color:rgba(255,255,255,0.08); -fx-background-radius:8; -fx-padding:3 8;");top.getChildren().addAll(il,sp,hl);Label vl=new Label(val);vl.setFont(Font.font("Helvetica",FontWeight.BOLD,32));vl.setTextFill(Color.web(TEXT));Label ll=new Label(label);ll.setFont(Font.font("Helvetica",12));ll.setTextFill(Color.web(TEXT2));c.getChildren().addAll(top,vl,ll);HBox.setHgrow(c,Priority.ALWAYS);return c;}
    private <T> TableView<T> tbl(){TableView<T> t=new TableView<>();t.setStyle("-fx-background-color:#1a1a1a; -fx-background-radius:14; -fx-border-color:"+BORDER+"; -fx-border-radius:14; -fx-table-cell-border-color:"+BORDER+";");return t;}
    private <T> TableColumn<T,String> col(String t,String p,double w){TableColumn<T,String> c=new TableColumn<>(t);c.setCellValueFactory(new PropertyValueFactory<>(p));c.setPrefWidth(w);return c;}
    private Button btn(String l,String c){Button b=new Button(l);b.setStyle("-fx-background-color:"+c+"; -fx-text-fill:white; -fx-cursor:hand; -fx-padding:9 18; -fx-background-radius:9; -fx-font-size:12; -fx-font-weight:bold;");b.setOnMouseEntered(e->b.setOpacity(0.88));b.setOnMouseExited(e->b.setOpacity(1.0));return b;}
}
