package com.esitec.views;

import com.esitec.dao.*;
import com.esitec.models.*;
import com.esitec.utils.*;
import com.esitec.views.components.*;
import javafx.animation.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class DashboardChefView {

    private static final String BG="#111111", CARD="#1a1a1a", SIDEBAR="#1e2d5a";
    private static final String BLUE="#1a56db", GREEN="#059669", ORANGE="#d97706";
    private static final String RED="#dc2626", PURPLE="#7c3aed";
    private static final String TEXT="#f1f1f1", TEXT2="#9ca3af", BORDER="#2a2a2a";

    private Stage stage; private Utilisateur user;
    private UtilisateurDAO userDAO=new UtilisateurDAO();
    private CoursDAO coursDAO=new CoursDAO();
    private SeanceDAO seanceDAO=new SeanceDAO();
    private JournalDAO journalDAO=new JournalDAO();
    private StackPane content=new StackPane();
    private Button btnActif=null;
    private Label lblPageTitre = new Label("Tableau de bord");

    public DashboardChefView(Stage s, Utilisateur u){stage=s;user=u;}

    public void afficher(){
        BorderPane root=new BorderPane();
        root.setStyle("-fx-background-color:"+BG+";");
        root.setLeft(sidebar());
        root.setTop(topbar());
        content.setStyle("-fx-background-color:"+BG+";");
        root.setCenter(content);
        show(pageAccueil());
        DatabaseManager.logAction(user.getId(),"CONNEXION","Chef "+user.getNomComplet()+" connecté");
        Scene sc=new Scene(root,1350,820);
        stage.setTitle("Chef de Département — ESITEC");
        stage.setScene(sc); stage.show();

        // Raccourci F11 = plein écran
        sc.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("F11"))
                stage.setFullScreen(!stage.isFullScreen());
        });
    }

    private HBox topbar(){
        HBox bar=new HBox(12); bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0,24,0,24)); bar.setPrefHeight(60);
        bar.setStyle("-fx-background-color:"+CARD+"; -fx-border-color:"+BORDER+"; -fx-border-width:0 0 1 0;");

        lblPageTitre.setFont(Font.font("Helvetica",FontWeight.BOLD,16));
        lblPageTitre.setTextFill(Color.web(TEXT));

        Region sp=new Region(); HBox.setHgrow(sp,Priority.ALWAYS);

        // Plein écran
        Button btnFS=new Button("⛶"); btnFS.setStyle(btnStyle("#444444"));
        btnFS.setTooltip(new Tooltip("Plein écran (F11)"));
        btnFS.setOnAction(e->stage.setFullScreen(!stage.isFullScreen()));

        // Notif
        int nb=userDAO.getEnAttenteValidation().size();
        StackPane notifBtn=new StackPane(); notifBtn.setPrefSize(34,34);
        notifBtn.setStyle("-fx-background-color:#222; -fx-background-radius:8; -fx-cursor:hand;");
        Label bell=new Label("🔔"); bell.setFont(Font.font(13));
        notifBtn.getChildren().add(bell);
        if(nb>0){
            Circle dot=new Circle(7); dot.setFill(Color.web(RED));
            Label dl=new Label(String.valueOf(nb)); dl.setFont(Font.font("Helvetica",FontWeight.BOLD,8)); dl.setTextFill(Color.WHITE);
            StackPane badge=new StackPane(dot,dl); badge.setTranslateX(10); badge.setTranslateY(-10);
            notifBtn.getChildren().add(badge);
        }

        // Avatar
        StackPane av=avatar(user.getPrenom(),BLUE);
        VBox ui=new VBox(1);
        Label un=new Label(user.getNomComplet()); un.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); un.setTextFill(Color.web(TEXT));
        Label ur=new Label("Chef de Département"); ur.setFont(Font.font("Helvetica",10)); ur.setTextFill(Color.web(TEXT2));
        ui.getChildren().addAll(un,ur);

        Button bdeco=new Button("Déconnexion");
        bdeco.setStyle("-fx-background-color:#3a0a0a; -fx-text-fill:#f87171; -fx-border-color:#7f1d1d; -fx-border-radius:8; -fx-background-radius:8; -fx-cursor:hand; -fx-padding:7 14; -fx-font-size:12;");
        bdeco.setOnAction(e->{ DatabaseManager.logAction(user.getId(),"DECONNEXION","Chef déconnecté"); new LoginView(stage).afficher(); });

        bar.getChildren().addAll(lblPageTitre,sp,btnFS,notifBtn,av,ui,bdeco);
        return bar;
    }

    private VBox sidebar(){
        VBox sb=new VBox(4); sb.setPrefWidth(230); sb.setPadding(new Insets(0,0,20,0));
        sb.setStyle("-fx-background-color:"+SIDEBAR+";");
        HBox lr=new HBox(10); lr.setAlignment(Pos.CENTER_LEFT); lr.setPadding(new Insets(20,16,20,16));
        lr.setStyle("-fx-border-color:rgba(255,255,255,0.1); -fx-border-width:0 0 1 0;");
        StackPane sq=new StackPane(); sq.setPrefSize(34,34); sq.setStyle("-fx-background-color:white; -fx-background-radius:8;");
        try { javafx.scene.image.Image li=new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png"),28,28,true,true); javafx.scene.image.ImageView lv=new javafx.scene.image.ImageView(li); sq.getChildren().add(lv); } catch(Exception ex) { Label sl=new Label("S"); sl.setFont(Font.font("Helvetica",FontWeight.BOLD,17)); sl.setTextFill(Color.web(SIDEBAR)); sq.getChildren().add(sl); }
        VBox lt=new VBox(1);
        Label ln=new Label("ESITEC"); ln.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); ln.setTextFill(Color.WHITE);
        Label ls=new Label("SUP de CO Dakar"); ls.setFont(Font.font("Helvetica",10)); ls.setTextFill(Color.web("rgba(255,255,255,0.45)"));
        lt.getChildren().addAll(ln,ls); lr.getChildren().addAll(sq,lt);

        Label sec=new Label("MENU PRINCIPAL"); sec.setFont(Font.font("Helvetica",FontWeight.BOLD,10));
        sec.setTextFill(Color.web("rgba(255,255,255,0.3)")); sec.setPadding(new Insets(18,16,8,16));

        Button[] btns={
            sBtn("🏠","Accueil"),
            sBtn("👥","Utilisateurs"),
            sBtn("📚","Cours"),
            sBtn("📋","Séances"),
            sBtn("📅","Calendrier"),
            sBtn("📊","Statistiques"),
            sBtn("📧","Envoyer un mail"),
            sBtn("🕐","Journal d'activité"),
            sBtn("📄","Export"),
        };
        setActif(btns[0]);
        btns[0].setOnAction(e->{setActif(btns[0]);lblPageTitre.setText("Tableau de bord");show(pageAccueil());});
        btns[1].setOnAction(e->{setActif(btns[1]);lblPageTitre.setText("Utilisateurs");show(pageUtilisateurs());});
        btns[2].setOnAction(e->{setActif(btns[2]);lblPageTitre.setText("Cours");show(pageCours());});
        btns[3].setOnAction(e->{setActif(btns[3]);lblPageTitre.setText("Séances");show(pageSeances());});
        btns[4].setOnAction(e->{setActif(btns[4]);lblPageTitre.setText("Calendrier");ScrollPane sp=new ScrollPane(new CalendrierPane(0,null));sp.setFitToWidth(true);sp.setStyle("-fx-background-color:transparent;");show(sp);});
        btns[5].setOnAction(e->{setActif(btns[5]);lblPageTitre.setText("Statistiques");ScrollPane sp=new ScrollPane(new StatistiquesPane());sp.setFitToWidth(true);sp.setStyle("-fx-background-color:transparent;");show(sp);});
        btns[6].setOnAction(e->{setActif(btns[6]);lblPageTitre.setText("Envoyer un mail");show(pageMail());});
        btns[7].setOnAction(e->{setActif(btns[7]);lblPageTitre.setText("Journal d'activité");show(pageJournal());});
        btns[8].setOnAction(e->{setActif(btns[8]);lblPageTitre.setText("Export");show(pageExport());});

        sb.getChildren().add(lr); sb.getChildren().add(sec);
        for(Button b:btns) sb.getChildren().add(b);

        // Version en bas
        Region spacerV=new Region(); VBox.setVgrow(spacerV,Priority.ALWAYS);
        Label ver=new Label("v1.0 — ESITEC 2025"); ver.setFont(Font.font("Helvetica",10));
        ver.setTextFill(Color.web("rgba(255,255,255,0.25)")); ver.setPadding(new Insets(0,16,0,16));
        sb.getChildren().addAll(spacerV,ver);
        return sb;
    }

    private Button sBtn(String i,String l){
        Button b=new Button(i+"   "+l); b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT); b.setFont(Font.font("Helvetica",13));
        b.setStyle(sOff());
        b.setOnMouseEntered(e->{if(b!=btnActif)b.setStyle(sHov());});
        b.setOnMouseExited(e->{if(b!=btnActif)b.setStyle(sOff());});
        return b;
    }
    private void setActif(Button b){if(btnActif!=null)btnActif.setStyle(sOff());btnActif=b;b.setStyle(sOn());}
    private String sOn() {return "-fx-background-color:rgba(255,255,255,0.13); -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:11 16; -fx-cursor:hand; -fx-border-color:white; -fx-border-width:0 0 0 3;";}
    private String sOff(){return "-fx-background-color:transparent; -fx-text-fill:rgba(255,255,255,0.55); -fx-padding:11 16; -fx-cursor:hand;";}
    private String sHov(){return "-fx-background-color:rgba(255,255,255,0.06); -fx-text-fill:rgba(255,255,255,0.9); -fx-padding:11 16; -fx-cursor:hand;";}

    private void show(Node p){
        FadeTransition ft=new FadeTransition(Duration.millis(180),p);
        ft.setFromValue(0); ft.setToValue(1);
        content.getChildren().setAll(p); ft.play();
    }

    // ── PAGE ACCUEIL ──────────────────────────────────────────────────
    private ScrollPane pageAccueil(){
        VBox box=new VBox(24); box.setPadding(new Insets(30)); box.setStyle("-fx-background-color:"+BG+";");
        Label t=new Label("Bonjour, "+user.getPrenom()+" 👋");
        t.setFont(Font.font("Helvetica",FontWeight.BOLD,26)); t.setTextFill(Color.web(TEXT));
        Label s=new Label("Voici l'état de la plateforme ESITEC en temps réel.");
        s.setFont(Font.font("Helvetica",14)); s.setTextFill(Color.web(TEXT2));

        int nbEns=userDAO.getParRole(Utilisateur.ROLE_ENSEIGNANT).size();
        int nbResp=userDAO.getParRole(Utilisateur.ROLE_RESPONSABLE).size();
        int nbCours=coursDAO.getTous().size();
        int nbVal=seanceDAO.compterSeancesParStatut(Seance.STATUT_VALIDE);
        int nbAtt=seanceDAO.compterSeancesParStatut(Seance.STATUT_EN_ATTENTE);
        int nbRej=seanceDAO.compterSeancesParStatut(Seance.STATUT_REJETE);

        // Alerte si séances en retard
        List<Cours> coursActifs=coursDAO.getTous();
        List<Cours> coursEnRetard=coursActifs.stream().filter(c->{
            int min=seanceDAO.getToutesSeances().stream().filter(sx->sx.getCoursId()==c.getId()&&"VALIDE".equals(sx.getStatut())).mapToInt(Seance::getDuree).sum();
            return c.getVolumeHoraire()>0 && (min/60.0)<(c.getVolumeHoraire()*0.3);
        }).collect(Collectors.toList());

        HBox kpis=new HBox(14);
        kpis.getChildren().addAll(
            kpi("👨‍🏫","Enseignants",""+nbEns,BLUE),
            kpi("👤","Responsables",""+nbResp,PURPLE),
            kpi("📚","Cours",""+nbCours,GREEN),
            kpi("✅","Validées",""+nbVal,GREEN),
            kpi("⏳","En attente",""+nbAtt,ORANGE),
            kpi("❌","Rejetées",""+nbRej,RED)
        );

        // Alerte retard
        if(!coursEnRetard.isEmpty()){
            HBox alerte=new HBox(12); alerte.setAlignment(Pos.CENTER_LEFT); alerte.setPadding(new Insets(14,20,14,20));
            alerte.setStyle("-fx-background-color:#1a1000; -fx-background-radius:10; -fx-border-color:"+ORANGE+"; -fx-border-radius:10; -fx-border-width:1;");
            Label ia=new Label("⚠"); ia.setFont(Font.font(18));
            Label la=new Label("Alerte retard : "+coursEnRetard.size()+" cours ont moins de 30% des heures effectuées — "+
                coursEnRetard.stream().map(Cours::getMatiere).collect(Collectors.joining(", ")));
            la.setTextFill(Color.web(ORANGE)); la.setFont(Font.font("Helvetica",FontWeight.BOLD,13)); la.setWrapText(true);
            alerte.getChildren().addAll(ia,la);
            box.getChildren().addAll(t,s,alerte,kpis);
        } else {
            box.getChildren().addAll(t,s,kpis);
        }

        // Progression
        VBox progCard=card("📈  Progression des cours");
        List<Seance> seances=seanceDAO.getToutesSeances();
        for(Cours c:coursActifs){
            int min=seances.stream().filter(sx->sx.getCoursId()==c.getId()&&"VALIDE".equals(sx.getStatut())).mapToInt(Seance::getDuree).sum();
            double pct=c.getVolumeHoraire()>0?Math.min(1.0,(min/60.0)/c.getVolumeHoraire()):0;
            String col=pct>=1.0?GREEN:pct>=0.5?BLUE:pct>=0.3?ORANGE:RED;
            HBox row=new HBox(14); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(10,14,10,14));
            row.setStyle("-fx-background-color:#222; -fx-background-radius:10;");
            Label nm=new Label(c.getMatiere()+"  ·  "+c.getClasse()); nm.setMinWidth(220); nm.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); nm.setTextFill(Color.web(TEXT));
            StackPane track=new StackPane(); track.setPrefSize(240,8); track.setStyle("-fx-background-color:#333; -fx-background-radius:4;");
            Pane fill=new Pane(); fill.setPrefHeight(8); fill.setPrefWidth(240*pct); fill.setStyle("-fx-background-color:"+col+"; -fx-background-radius:4;"); StackPane.setAlignment(fill,Pos.CENTER_LEFT);
            track.getChildren().add(fill);
            Label pc=new Label((int)(pct*100)+"%"); pc.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); pc.setTextFill(Color.web(col)); pc.setMinWidth(40);
            Label vh=new Label((min/60)+"h / "+c.getVolumeHoraire()+"h"); vh.setFont(Font.font("Helvetica",11)); vh.setTextFill(Color.web(TEXT2));
            // Enseignant
            Label ens=new Label("👨‍🏫 "+c.getNomEnseignant()); ens.setFont(Font.font("Helvetica",11)); ens.setTextFill(Color.web(TEXT2)); ens.setMinWidth(160);
            row.getChildren().addAll(nm,track,pc,vh,ens);
            progCard.getChildren().add(row);
        }
        if(coursActifs.isEmpty()){Label lv=new Label("Aucun cours assigné."); lv.setTextFill(Color.web(TEXT2)); progCard.getChildren().add(lv);}

        // Comptes en attente
        List<Utilisateur> enAtt=userDAO.getEnAttenteValidation();
        if(!enAtt.isEmpty()){
            VBox attCard=new VBox(10); attCard.setPadding(new Insets(20,24,20,24));
            attCard.setStyle("-fx-background-color:#1a1200; -fx-background-radius:14; -fx-border-color:"+ORANGE+"; -fx-border-radius:14; -fx-border-width:1;");
            Label atT=new Label("🔔  "+enAtt.size()+" compte(s) en attente de validation");
            atT.setFont(Font.font("Helvetica",FontWeight.BOLD,14)); atT.setTextFill(Color.web(ORANGE));
            attCard.getChildren().add(atT);
            for(Utilisateur u:enAtt){
                HBox row=new HBox(12); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(8,14,8,14));
                row.setStyle("-fx-background-color:#222; -fx-background-radius:8;");
                Label inf=new Label(u.getNomComplet()+"  ·  "+u.getEmail()+"  ("+u.getRole()+")");
                inf.setTextFill(Color.web(TEXT2)); HBox.setHgrow(inf,Priority.ALWAYS);
                Button bv=btn("✓ Valider",GREEN);
                bv.setOnAction(e->{userDAO.validerCompte(u.getId(),true); DatabaseManager.logAction(user.getId(),"VALIDATION_COMPTE",u.getNomComplet()+" validé"); show(pageAccueil()); NotificationService.succes(stage,u.getNomComplet()+" validé !");});
                row.getChildren().addAll(inf,bv); attCard.getChildren().add(row);
            }
            box.getChildren().addAll(progCard,attCard);
        } else { box.getChildren().add(progCard); }

        ScrollPane sp=new ScrollPane(box); sp.setFitToWidth(true); sp.setStyle("-fx-background-color:transparent; -fx-background:transparent;"); return sp;
    }

    // ── PAGE UTILISATEURS avec recherche ─────────────────────────────
    private VBox pageUtilisateurs(){
        VBox box=page("👥  Gestion des utilisateurs");
        // Barre recherche
        TextField tfRecherche=new TextField(); tfRecherche.setPromptText("🔍  Rechercher par nom, email, rôle...");
        tfRecherche.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-prompt-text-fill:#555; -fx-border-color:"+BORDER+"; -fx-border-radius:10; -fx-background-radius:10; -fx-padding:10 14; -fx-font-size:13;");
        tfRecherche.setPrefWidth(380);

        TableView<Utilisateur> t=tbl();
        t.getColumns().addAll(col("ID","id",55),col("Nom","nom",130),col("Prénom","prenom",130),col("Email","email",220),col("Rôle","role",175));
        TableColumn<Utilisateur,String> cActif=new TableColumn<>("Statut");
        cActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        cActif.setCellFactory(col2 -> new TableCell<>(){
            @Override protected void updateItem(String item, boolean empty){
                super.updateItem(item,empty);
                if(empty||getTableRow().getItem()==null){setText(null);setStyle("");}
                else{Utilisateur u=(Utilisateur)getTableRow().getItem();
                    if(u.isActif()){setText("✅ Actif");setStyle("-fx-text-fill:#22c55e;-fx-font-weight:bold;");}
                    else{setText("⛔ Inactif");setStyle("-fx-text-fill:#ef4444;-fx-font-weight:bold;");}}
            }
        });
        t.getColumns().add(cActif);
        ObservableList<Utilisateur> tous=FXCollections.observableArrayList(userDAO.getTous());
        ObservableList<Utilisateur> data=FXCollections.observableArrayList(tous);
        t.setItems(data);
        VBox.setVgrow(t,Priority.ALWAYS);

        // Recherche en temps réel
        tfRecherche.textProperty().addListener((o,ov,nv)->{
            String q=nv.toLowerCase().trim();
            data.setAll(tous.stream().filter(u->
                u.getNom().toLowerCase().contains(q)||u.getPrenom().toLowerCase().contains(q)||
                u.getEmail().toLowerCase().contains(q)||u.getRole().toLowerCase().contains(q)
            ).collect(Collectors.toList()));
        });

        HBox acts=new HBox(10);
        Button b1=btn("+ Ajouter",BLUE), b2=btn("✓ Valider",GREEN), b3=btn("✕ Désactiver",ORANGE);
        Button b4=btn("🗑 Supprimer",RED), b5=btn("📧 Envoyer mail",PURPLE);
        b1.setOnAction(e->dialogAjoutUser(tous,data,tfRecherche));
        b2.setOnAction(e->{Utilisateur s=t.getSelectionModel().getSelectedItem(); if(s!=null){userDAO.validerCompte(s.getId(),true);tous.setAll(userDAO.getTous());data.setAll(tous);DatabaseManager.logAction(user.getId(),"ACTIVATION",s.getNomComplet()+" activé");NotificationService.succes(stage,s.getNomComplet()+" activé !");}});
        b3.setOnAction(e->{Utilisateur s=t.getSelectionModel().getSelectedItem(); if(s!=null){userDAO.validerCompte(s.getId(),false);tous.setAll(userDAO.getTous());data.setAll(tous);NotificationService.avertissement(stage,s.getNomComplet()+" désactivé.");}});
        b4.setOnAction(e->{Utilisateur s=t.getSelectionModel().getSelectedItem(); if(s!=null){Alert a=new Alert(Alert.AlertType.CONFIRMATION,"Supprimer "+s.getNomComplet()+" ?",ButtonType.YES,ButtonType.NO);if(a.showAndWait().orElse(ButtonType.NO)==ButtonType.YES){userDAO.supprimer(s.getId());tous.setAll(userDAO.getTous());data.setAll(tous);DatabaseManager.logAction(user.getId(),"SUPPRESSION_USER",s.getNomComplet()+" supprimé");NotificationService.info(stage,"Supprimé.");}}});
        b5.setOnAction(e->{Utilisateur s=t.getSelectionModel().getSelectedItem(); if(s!=null)dialogEnvoiMail(s); else NotificationService.avertissement(stage,"Sélectionnez un utilisateur.");});
        acts.getChildren().addAll(b1,b2,b3,b4,b5);
        box.getChildren().addAll(tfRecherche,acts,t); return box;
    }

    // ── PAGE COURS avec recherche ────────────────────────────────────
    private VBox pageCours(){
        VBox box=page("📚  Cours assignés");
        TextField tfR=new TextField(); tfR.setPromptText("🔍  Rechercher matière ou classe...");
        tfR.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-prompt-text-fill:#555; -fx-border-color:"+BORDER+"; -fx-border-radius:10; -fx-background-radius:10; -fx-padding:10 14; -fx-font-size:13;");
        tfR.setPrefWidth(380);
        TableView<Cours> t=tbl(); t.getColumns().addAll(col("Matière","matiere",190),col("Classe","classe",150),col("Enseignant","nomEnseignant",230),col("Volume (h)","volumeHoraire",120));
        ObservableList<Cours> tous=FXCollections.observableArrayList(coursDAO.getTous());
        ObservableList<Cours> data=FXCollections.observableArrayList(tous); t.setItems(data);
        tfR.textProperty().addListener((o,ov,nv)->{String q=nv.toLowerCase(); data.setAll(tous.stream().filter(c->c.getMatiere().toLowerCase().contains(q)||c.getClasse().toLowerCase().contains(q)||c.getNomEnseignant().toLowerCase().contains(q)).collect(Collectors.toList()));});
        VBox.setVgrow(t,Priority.ALWAYS);
        HBox acts=new HBox(10);
        Button b1=btn("+ Assigner cours",BLUE), b2=btn("🗑 Supprimer",RED);
        b1.setOnAction(e->dialogAjoutCours(tous,data));
        b2.setOnAction(e->{Cours s=t.getSelectionModel().getSelectedItem(); if(s!=null){coursDAO.supprimer(s.getId());tous.setAll(coursDAO.getTous());data.setAll(tous);NotificationService.info(stage,"Cours supprimé.");}});
        acts.getChildren().addAll(b1,b2);
        box.getChildren().addAll(tfR,acts,t); return box;
    }

    // ── PAGE SÉANCES avec recherche ───────────────────────────────────
    private VBox pageSeances(){
        VBox box=page("📋  Toutes les séances");
        TextField tfR=new TextField(); tfR.setPromptText("🔍  Rechercher par cours, classe, statut...");
        tfR.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-prompt-text-fill:#555; -fx-border-color:"+BORDER+"; -fx-border-radius:10; -fx-background-radius:10; -fx-padding:10 14; -fx-font-size:13;");
        tfR.setPrefWidth(380);
        TableView<Seance> t=tbl();
        t.getColumns().addAll(col("Date","date",110),col("Cours","nomCours",160),col("Classe","classeNom",130),col("Durée (min)","duree",100),col("Contenu","contenu",260),col("Statut","statut",110));
        t.setRowFactory(tv->new TableRow<>(){
            @Override protected void updateItem(Seance x,boolean e){super.updateItem(x,e);
                if(x==null||e)setStyle("-fx-background-color:transparent;");
                else setStyle(switch(x.getStatut()){case "VALIDE"->"-fx-background-color:#0a1a0f;"; case "REJETE"->"-fx-background-color:#1a0a0a;"; default->"-fx-background-color:#1a1500;";});
            }
        });
        ObservableList<Seance> tous=FXCollections.observableArrayList(seanceDAO.getToutesSeances());
        ObservableList<Seance> data=FXCollections.observableArrayList(tous); t.setItems(data);
        tfR.textProperty().addListener((o,ov,nv)->{String q=nv.toLowerCase(); data.setAll(tous.stream().filter(s->s.getNomCours().toLowerCase().contains(q)||s.getClasseNom().toLowerCase().contains(q)||s.getStatut().toLowerCase().contains(q)||s.getContenu().toLowerCase().contains(q)).collect(Collectors.toList()));});
        VBox.setVgrow(t,Priority.ALWAYS);
        Button br=btn("↻ Rafraîchir",BLUE); br.setOnAction(e->{tous.setAll(seanceDAO.getToutesSeances());data.setAll(tous);});
        box.getChildren().addAll(tfR,new HBox(br),t); return box;
    }

    // ── PAGE MAIL ─────────────────────────────────────────────────────
    private VBox pageMail(){
        VBox box=page("📧  Envoyer un email");
        VBox card=card("Composer un message");
        card.setMaxWidth(700);

        // Config SMTP
        VBox configBox=new VBox(8); configBox.setPadding(new Insets(14,18,14,18));
        configBox.setStyle("-fx-background-color:#222; -fx-background-radius:10; -fx-border-color:"+BORDER+"; -fx-border-radius:10;");
        Label lconf=new Label("⚙  Configuration SMTP (Gmail)"); lconf.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lconf.setTextFill(Color.web(TEXT2));
        HBox confRow=new HBox(10);
        TextField tfFrom=new TextField(EmailService.isConfigured()?"Configuré":""); tfFrom.setPromptText("email@gmail.com");
        tfFrom.setStyle("-fx-background-color:#1a1a1a; -fx-text-fill:"+TEXT+"; -fx-border-color:"+BORDER+"; -fx-border-radius:8; -fx-background-radius:8; -fx-padding:8 12;");
        PasswordField pfPass=new PasswordField(); pfPass.setPromptText("Mot de passe app Gmail");
        pfPass.setStyle("-fx-background-color:#1a1a1a; -fx-text-fill:"+TEXT+"; -fx-border-color:"+BORDER+"; -fx-border-radius:8; -fx-background-radius:8; -fx-padding:8 12;");
        Button bSaveConf=btn("Sauvegarder",BLUE);
        bSaveConf.setOnAction(e->{EmailService.setConfig(tfFrom.getText(),pfPass.getText()); NotificationService.succes(stage,"Configuration sauvegardée.");});
        confRow.getChildren().addAll(tfFrom,pfPass,bSaveConf);
        configBox.getChildren().addAll(lconf,confRow);

        // Destinataires
        Label lDest=new Label("Destinataire(s)"); lDest.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lDest.setTextFill(Color.web(TEXT2));
        HBox destRow=new HBox(10); destRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> cbDest=new ComboBox<>();
        cbDest.getItems().add("Tous les utilisateurs");
        cbDest.getItems().add("Tous les enseignants");
        cbDest.getItems().add("Tous les responsables");
        userDAO.getTous().forEach(u->cbDest.getItems().add(u.getEmail()+" ("+u.getNomComplet()+")"));
        cbDest.setValue("Tous les utilisateurs");
        cbDest.setPrefWidth(380); cbDest.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-border-color:"+BORDER+"; -fx-border-radius:8; -fx-background-radius:8;");
        destRow.getChildren().add(cbDest);

        // Sujet
        Label lSujet=new Label("Sujet"); lSujet.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lSujet.setTextFill(Color.web(TEXT2));
        TextField tfSujet=new TextField("[ESITEC] "); tfSujet.setPrefWidth(500);
        tfSujet.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-border-color:"+BORDER+"; -fx-border-radius:8; -fx-background-radius:8; -fx-padding:10 14;");

        // Corps
        Label lCorps=new Label("Message"); lCorps.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lCorps.setTextFill(Color.web(TEXT2));
        TextArea taCorps=new TextArea();
        taCorps.setPromptText("Rédigez votre message ici...\n\nVous pouvez utiliser du HTML pour le formatage.");
        taCorps.setPrefRowCount(8);
        taCorps.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-border-color:"+BORDER+"; -fx-border-radius:8; -fx-background-radius:8; -fx-control-inner-background:#222;");

        // Templates rapides
        Label lTpl=new Label("Templates rapides"); lTpl.setFont(Font.font("Helvetica",FontWeight.BOLD,12)); lTpl.setTextFill(Color.web(TEXT2));
        HBox tplRow=new HBox(10);
        Button t1=btn("📋 Rappel saisie",ORANGE), t2=btn("🎉 Félicitations",GREEN), t3=btn("📅 Réunion",BLUE);
        t1.setOnAction(e->{ tfSujet.setText("[ESITEC] Rappel — Saisie des séances"); taCorps.setText("Bonjour,\n\nNous vous rappelons de bien vouloir saisir vos séances sur la plateforme ESITEC.\nMerci de tenir votre cahier de texte à jour.\n\nCordialement,\nLa Direction ESITEC");});
        t2.setOnAction(e->{ tfSujet.setText("[ESITEC] Félicitations pour votre cours"); taCorps.setText("Bonjour,\n\nNous vous félicitons pour la qualité de votre enseignement et la régularité de vos saisies.\n\nCordialement,\nLa Direction ESITEC");});
        t3.setOnAction(e->{ tfSujet.setText("[ESITEC] Convocation — Réunion pédagogique"); taCorps.setText("Bonjour,\n\nVous êtes convoqué(e) à une réunion pédagogique.\nDate : À préciser\nLieu : Salle de conférence ESITEC\n\nCordialement,\nLa Direction ESITEC");});
        tplRow.getChildren().addAll(t1,t2,t3);

        // Bouton envoi
        Button bEnvoi=new Button("📧  Envoyer le message");
        bEnvoi.setPrefHeight(46); bEnvoi.setMaxWidth(Double.MAX_VALUE);
        bEnvoi.setFont(Font.font("Helvetica",FontWeight.BOLD,14));
        bEnvoi.setStyle("-fx-background-color:"+BLUE+"; -fx-text-fill:white; -fx-cursor:hand; -fx-background-radius:10;");
        bEnvoi.setOnAction(e->{
            if(tfSujet.getText().trim().isEmpty()||taCorps.getText().trim().isEmpty()){
                NotificationService.avertissement(stage,"Remplissez le sujet et le message."); return;
            }
            if(!EmailService.isConfigured()){
                NotificationService.avertissement(stage,"Configurez d'abord votre email SMTP.");
                return;
            }
            List<String> destinataires=new ArrayList<>();
            String sel=cbDest.getValue();
            if(sel.startsWith("Tous les utilisateurs")) userDAO.getTous().forEach(u->destinataires.add(u.getEmail()));
            else if(sel.startsWith("Tous les enseignants")) userDAO.getParRole(Utilisateur.ROLE_ENSEIGNANT).forEach(u->destinataires.add(u.getEmail()));
            else if(sel.startsWith("Tous les responsables")) userDAO.getParRole(Utilisateur.ROLE_RESPONSABLE).forEach(u->destinataires.add(u.getEmail()));
            else destinataires.add(sel.split(" ")[0]);

            int ok=0;
            for(String dest:destinataires){
                if(EmailService.envoyerEmail(dest,tfSujet.getText(),taCorps.getText())) ok++;
            }
            DatabaseManager.logAction(user.getId(),"ENVOI_EMAIL","Email envoyé à "+ok+"/"+destinataires.size()+" destinataires : "+tfSujet.getText());
            NotificationService.succes(stage,"Email envoyé à "+ok+"/"+destinataires.size()+" destinataires !");
        });

        card.getChildren().addAll(configBox, lDest, destRow, lSujet, tfSujet, lCorps, taCorps, lTpl, tplRow, bEnvoi);
        box.getChildren().add(card);
        return box;
    }

    // ── PAGE JOURNAL ──────────────────────────────────────────────────
    private VBox pageJournal(){
        VBox box=page("🕐  Journal d'activité");
        TextField tfR=new TextField(); tfR.setPromptText("🔍  Filtrer les actions...");
        tfR.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-prompt-text-fill:#555; -fx-border-color:"+BORDER+"; -fx-border-radius:10; -fx-background-radius:10; -fx-padding:10 14; -fx-font-size:13;");
        tfR.setPrefWidth(360);

        TableView<JournalDAO.EntreeJournal> t=new TableView<>();
        t.setStyle("-fx-background-color:#1a1a1a; -fx-border-color:"+BORDER+"; -fx-border-radius:14;");
        TableColumn<JournalDAO.EntreeJournal,String> cDate=new TableColumn<>("Date/Heure");
        cDate.setCellValueFactory(new PropertyValueFactory<>("dateHeure")); cDate.setPrefWidth(150);
        TableColumn<JournalDAO.EntreeJournal,String> cUser=new TableColumn<>("Utilisateur");
        cUser.setCellValueFactory(new PropertyValueFactory<>("utilisateurNom")); cUser.setPrefWidth(180);
        TableColumn<JournalDAO.EntreeJournal,String> cAction=new TableColumn<>("Action");
        cAction.setCellValueFactory(new PropertyValueFactory<>("action")); cAction.setPrefWidth(160);
        TableColumn<JournalDAO.EntreeJournal,String> cDetails=new TableColumn<>("Détails");
        cDetails.setCellValueFactory(new PropertyValueFactory<>("details")); cDetails.setPrefWidth(400);
        t.getColumns().addAll(cDate,cUser,cAction,cDetails);
        t.setRowFactory(tv->new TableRow<>(){
            @Override protected void updateItem(JournalDAO.EntreeJournal x,boolean e){super.updateItem(x,e);
                if(x==null||e)setStyle("-fx-background-color:transparent;");
                else setStyle(switch(x.action){
                    case "CONNEXION","DECONNEXION"->"-fx-background-color:#0a1a2a;";
                    case "ENVOI_EMAIL"->"-fx-background-color:#0a001a;";
                    case "SUPPRESSION_USER"->"-fx-background-color:#1a0a0a;";
                    default->"-fx-background-color:transparent;";
                });
            }
        });
        ObservableList<JournalDAO.EntreeJournal> tous=FXCollections.observableArrayList(journalDAO.getTout());
        ObservableList<JournalDAO.EntreeJournal> data=FXCollections.observableArrayList(tous);
        t.setItems(data);
        VBox.setVgrow(t,Priority.ALWAYS);

        tfR.textProperty().addListener((o,ov,nv)->{String q=nv.toLowerCase();
            data.setAll(tous.stream().filter(j->j.action.toLowerCase().contains(q)||j.details.toLowerCase().contains(q)||j.utilisateurNom.toLowerCase().contains(q)).collect(Collectors.toList()));
        });

        HBox acts=new HBox(10);
        Button br=btn("↻ Rafraîchir",BLUE); br.setOnAction(e->{tous.setAll(journalDAO.getTout());data.setAll(tous);});
        Button beff=btn("🗑 Effacer journal",RED); beff.setOnAction(e->{
            Alert a=new Alert(Alert.AlertType.CONFIRMATION,"Effacer tout le journal ?",ButtonType.YES,ButtonType.NO);
            if(a.showAndWait().orElse(ButtonType.NO)==ButtonType.YES){journalDAO.effacer();tous.clear();data.clear();NotificationService.info(stage,"Journal effacé.");}
        });
        acts.getChildren().addAll(tfR,br,beff);
        box.getChildren().addAll(acts,t); return box;
    }

    // ── PAGE EXPORT ───────────────────────────────────────────────────
    private VBox pageExport(){
        VBox box=page("📄  Export — Fiche de suivi pédagogique");
        VBox c=card("Générer une fiche de suivi"); c.setMaxWidth(600);
        Label li=new Label("Sélectionnez un cours et le format d'export."); li.setTextFill(Color.web(TEXT2));
        ComboBox<Cours> cb=new ComboBox<>(FXCollections.observableArrayList(coursDAO.getTous()));
        cb.setPromptText("Choisir un cours..."); cb.setPrefWidth(440);
        cb.setStyle("-fx-background-color:#222; -fx-text-fill:"+TEXT+"; -fx-border-color:"+BORDER+"; -fx-border-radius:8; -fx-background-radius:8;");
        HBox btns=new HBox(12);
        Button bp=btn("📄 Générer PDF",BLUE), be=btn("📊 Générer Excel",GREEN);
        bp.setOnAction(e->exporter(cb.getValue(),true)); be.setOnAction(e->exporter(cb.getValue(),false));
        btns.getChildren().addAll(bp,be);
        c.getChildren().addAll(li,new Label("Cours :"){{setFont(Font.font("Helvetica",FontWeight.BOLD,12));setTextFill(Color.web(TEXT2));}},cb,btns);
        box.getChildren().add(c); return box;
    }

    private void exporter(Cours c,boolean pdf){
        if(c==null){NotificationService.avertissement(stage,"Sélectionnez un cours.");return;}
        List<Seance> s=seanceDAO.getToutesSeances().stream().filter(x->x.getCoursId()==c.getId()).toList();
        FileChooser fc=new FileChooser(); fc.setInitialFileName("fiche_"+c.getMatiere().replaceAll(" ","_")+(pdf?".pdf":".xlsx"));
        fc.getExtensionFilters().add(pdf?new FileChooser.ExtensionFilter("PDF","*.pdf"):new FileChooser.ExtensionFilter("Excel","*.xlsx"));
        File f=fc.showSaveDialog(stage);
        if(f!=null){
            boolean ok=pdf?PdfGenerator.genererFicheSuivi(c,s,c.getNomEnseignant(),f.getAbsolutePath()):ExcelGenerator.genererFicheSuivi(c,s,c.getNomEnseignant(),f.getAbsolutePath());
            if(ok){DatabaseManager.logAction(user.getId(),"EXPORT","Fiche "+(pdf?"PDF":"Excel")+" générée : "+c.getMatiere()); NotificationService.succes(stage,"Fichier généré !");}
            else NotificationService.erreur(stage,"Erreur génération.");
        }
    }

    // ── DIALOGUE MAIL RAPIDE ─────────────────────────────────────────
    private void dialogEnvoiMail(Utilisateur dest){
        Dialog<Void> d=new Dialog<>(); d.setTitle("Envoyer un email à "+dest.getNomComplet());
        ButtonType bs=new ButtonType("Envoyer",ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(bs,ButtonType.CANCEL);
        VBox g=new VBox(10); g.setPadding(new Insets(20));
        TextField tfS=new TextField("[ESITEC] "); tfS.setPrefWidth(400);
        TextArea tfC=new TextArea(); tfC.setPrefRowCount(5); tfC.setPromptText("Votre message...");
        g.getChildren().addAll(new Label("Sujet :"),tfS,new Label("Message :"),tfC);
        d.getDialogPane().setContent(g); d.getDialogPane().setPrefWidth(460);
        d.setResultConverter(bt->{
            if(bt==bs){
                if(!EmailService.isConfigured()){NotificationService.avertissement(stage,"Configurez d'abord SMTP dans Envoyer un mail.");return null;}
                boolean ok=EmailService.envoyerEmail(dest.getEmail(),tfS.getText(),tfC.getText());
                DatabaseManager.logAction(user.getId(),"ENVOI_EMAIL","Mail à "+dest.getEmail()+": "+tfS.getText());
                if(ok) NotificationService.succes(stage,"Email envoyé à "+dest.getEmail()+"!");
                else NotificationService.erreur(stage,"Erreur envoi. Vérifiez la config SMTP.");
            } return null;
        });
        d.showAndWait();
    }

    // ── DIALOGUES AJOUT ───────────────────────────────────────────────
    private void dialogAjoutUser(ObservableList<Utilisateur> tous, ObservableList<Utilisateur> data, TextField tfRecherche){
        Dialog<Utilisateur> d=new Dialog<>(); d.setTitle("Ajouter un utilisateur");
        ButtonType bs=new ButtonType("Ajouter",ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(bs,ButtonType.CANCEL);
        GridPane g=new GridPane(); g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(20));
        TextField tfN=new TextField(),tfP=new TextField(),tfE=new TextField(); PasswordField pfM=new PasswordField();
        ComboBox<String> cb=new ComboBox<>(FXCollections.observableArrayList(Utilisateur.ROLE_ENSEIGNANT,Utilisateur.ROLE_RESPONSABLE,Utilisateur.ROLE_CHEF));
        cb.setValue(Utilisateur.ROLE_ENSEIGNANT);
        CheckBox ck=new CheckBox("Compte actif"); ck.setSelected(true);
        g.add(new Label("Nom:"),0,0); g.add(tfN,1,0); g.add(new Label("Prénom:"),0,1); g.add(tfP,1,1);
        g.add(new Label("Email:"),0,2); g.add(tfE,1,2); g.add(new Label("Mot de passe:"),0,3); g.add(pfM,1,3);
        g.add(new Label("Rôle:"),0,4); g.add(cb,1,4); g.add(ck,1,5);
        d.getDialogPane().setContent(g);
        d.setResultConverter(bt->{if(bt==bs){Utilisateur u=new Utilisateur(tfN.getText(),tfP.getText(),tfE.getText(),pfM.getText(),cb.getValue()); u.setActif(ck.isSelected()); return u;} return null;});
        d.showAndWait().ifPresent(u->{if(userDAO.ajouter(u)){tous.setAll(userDAO.getTous());tfRecherche.setText("");data.setAll(tous);DatabaseManager.logAction(user.getId(),"AJOUT_UTILISATEUR",u.getNomComplet()+" ajouté ("+u.getRole()+")");NotificationService.succes(stage,u.getNomComplet()+" ajouté !");} else NotificationService.erreur(stage,"Email déjà utilisé.");});
    }

    private void dialogAjoutCours(ObservableList<Cours> tous, ObservableList<Cours> data){
        Dialog<Cours> d=new Dialog<>(); d.setTitle("Assigner un cours");
        ButtonType bs=new ButtonType("Assigner",ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(bs,ButtonType.CANCEL);
        GridPane g=new GridPane(); g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(20));
        TextField tfM=new TextField(),tfC=new TextField(); Spinner<Integer> sv=new Spinner<>(1,500,30);
        ComboBox<Utilisateur> ce=new ComboBox<>(FXCollections.observableArrayList(userDAO.getParRole(Utilisateur.ROLE_ENSEIGNANT)));
        g.add(new Label("Matière:"),0,0); g.add(tfM,1,0); g.add(new Label("Classe:"),0,1); g.add(tfC,1,1);
        g.add(new Label("Enseignant:"),0,2); g.add(ce,1,2); g.add(new Label("Volume (h):"),0,3); g.add(sv,1,3);
        d.getDialogPane().setContent(g);
        d.setResultConverter(bt->{if(bt==bs&&ce.getValue()!=null)return new Cours(tfM.getText(),tfC.getText(),ce.getValue().getId(),sv.getValue()); return null;});
        d.showAndWait().ifPresent(c->{if(coursDAO.ajouter(c)){tous.setAll(coursDAO.getTous());data.setAll(tous);DatabaseManager.logAction(user.getId(),"AJOUT_COURS",c.getMatiere()+" assigné à "+c.getClasse());NotificationService.succes(stage,"Cours assigné !");}});
    }

    // ── HELPERS UI ────────────────────────────────────────────────────
    private VBox page(String titre){
        VBox b=new VBox(18); b.setPadding(new Insets(28)); b.setStyle("-fx-background-color:"+BG+";");
        Label l=new Label(titre); l.setFont(Font.font("Helvetica",FontWeight.BOLD,22)); l.setTextFill(Color.web(TEXT));
        b.getChildren().add(l); VBox.setVgrow(b,Priority.ALWAYS); return b;
    }
    private VBox card(String titre){
        VBox c=new VBox(14); c.setPadding(new Insets(22,24,22,24));
        c.setStyle("-fx-background-color:"+CARD+"; -fx-background-radius:14; -fx-border-color:"+BORDER+"; -fx-border-radius:14; -fx-border-width:1;");
        Label l=new Label(titre); l.setFont(Font.font("Helvetica",FontWeight.BOLD,14)); l.setTextFill(Color.web(TEXT));
        c.getChildren().add(l); return c;
    }
    private VBox kpi(String ico,String label,String val,String col){
        VBox c=new VBox(6); c.setAlignment(Pos.CENTER_LEFT); c.setPadding(new Insets(18,22,18,22));
        c.setStyle("-fx-background-color:"+CARD+"; -fx-background-radius:14; -fx-border-color:"+BORDER+"; -fx-border-radius:14;");
        Label il=new Label(ico); il.setFont(Font.font(20));
        Label vl=new Label(val); vl.setFont(Font.font("Helvetica",FontWeight.BOLD,28)); vl.setTextFill(Color.web(col));
        Label ll=new Label(label); ll.setFont(Font.font("Helvetica",11)); ll.setTextFill(Color.web(TEXT2));
        c.getChildren().addAll(il,vl,ll); HBox.setHgrow(c,Priority.ALWAYS); return c;
    }
    private StackPane avatar(String prenom, String col){
        StackPane av=new StackPane(); av.setPrefSize(34,34); av.setStyle("-fx-background-color:"+col+"; -fx-background-radius:17;");
        Label ini=new Label(prenom.substring(0,1).toUpperCase()); ini.setFont(Font.font("Helvetica",FontWeight.BOLD,13)); ini.setTextFill(Color.WHITE);
        av.getChildren().add(ini); return av;
    }
    private <T> TableView<T> tbl(){
        TableView<T> t=new TableView<>();
        t.setStyle("-fx-background-color:#1a1a1a; -fx-border-color:"+BORDER+"; -fx-border-radius:14; -fx-table-cell-border-color:"+BORDER+";");
        return t;
    }
    private <T> TableColumn<T,String> col(String t,String p,double w){
        TableColumn<T,String> c=new TableColumn<>(t); c.setCellValueFactory(new PropertyValueFactory<>(p)); c.setPrefWidth(w); return c;
    }
    private Button btn(String label,String col){
        Button b=new Button(label);
        b.setStyle("-fx-background-color:"+col+"; -fx-text-fill:white; -fx-cursor:hand; -fx-padding:9 18; -fx-background-radius:9; -fx-font-size:12; -fx-font-weight:bold;");
        b.setOnMouseEntered(e->b.setOpacity(0.85)); b.setOnMouseExited(e->b.setOpacity(1.0)); return b;
    }
    private String btnStyle(String col){return "-fx-background-color:"+col+"; -fx-text-fill:white; -fx-cursor:hand; -fx-padding:6 12; -fx-background-radius:8; -fx-font-size:13;";}
}
