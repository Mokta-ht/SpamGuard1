package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

import java.text.NumberFormat;
import java.util.Locale;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {
    private static final String STATE_ANALYSE_START = "analyse_start";

    private EditText messageInput;
    private Button analyseButton;
    private ProgressBar loadingIndicator;
    private TextView errorMessage;
    private TextView messageCounter;
    private MaterialCardView resultPanel;
    private TextView resultLabel;
    private TextView resultConfidence;
    private TextView resultProbability;
    private TextView resultAdvice;
    private TextView resultDuration;
    private LinearProgressIndicator confidenceBar;
    private Chip chipServeur;
    private AnalyseViewModel viewModel;
    private long analyseStartTime = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (savedInstanceState != null) {
            analyseStartTime = savedInstanceState.getLong(STATE_ANALYSE_START, -1L);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        messageInput = findViewById(R.id.message_input);
        analyseButton = findViewById(R.id.analyse_button);
        loadingIndicator = findViewById(R.id.loading_indicator);
        errorMessage = findViewById(R.id.error_message);
        messageCounter = findViewById(R.id.message_counter);
        resultPanel = findViewById(R.id.result_panel);
        resultLabel = findViewById(R.id.result_label);
        resultConfidence = findViewById(R.id.result_confidence);
        resultProbability = findViewById(R.id.result_probability);
        resultAdvice = findViewById(R.id.result_advice);
        resultDuration = findViewById(R.id.result_duration);
        confidenceBar = findViewById(R.id.confidence_bar);
        chipServeur = findViewById(R.id.chipServeur);
        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        actualiserCompteur(messageInput.getText().length());
        messageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                actualiserCompteur(s.length());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_document) {
                ouvrirDocumentTp();
                return true;
            }
            if (itemId == R.id.action_modele) {
                startActivity(new Intent(this, ModeleActivity.class));
                return true;
            }
            if (itemId == R.id.action_historique) {
                startActivity(new Intent(this, HistoriqueActivity.class));
                return true;
            }
            return false;
        });

        findViewById(R.id.paste_button).setOnClickListener(view -> collerDepuisPressePapiers());
        findViewById(R.id.example_scam_button).setOnClickListener(view ->
                remplirExemple(R.string.example_scam_message));
        findViewById(R.id.example_normal_button).setOnClickListener(view ->
                remplirExemple(R.string.example_normal_message));
        analyseButton.setOnClickListener(view -> lancerAnalyse());
        messageInput.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                viewModel.effacerErreur();
            }
        });

        viewModel.getChargement().observe(this, this::afficherChargement);
        viewModel.getErreur().observe(this, this::afficherErreur);
        viewModel.getAnalyse().observe(this, this::afficherResultat);
        viewModel.getEtatServeur().observe(this, this::afficherEtatServeur);
        chipServeur.setOnClickListener(view -> viewModel.verifierServeur());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong(STATE_ANALYSE_START, analyseStartTime);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.verifierServeur();
        }
    }

    private void afficherEtatServeur(Resultat<EtatServeur> resultat) {
        if (resultat == null || resultat.etat == Resultat.Etat.CHARGEMENT) {
            chipServeur.setText(R.string.server_checking);
            chipServeur.setChipBackgroundColor(
                    ColorStateList.valueOf(getColor(R.color.on_primary_20)));
            chipServeur.setTextColor(getColor(R.color.on_primary));
            chipServeur.setContentDescription(getString(R.string.server_checking));
            return;
        }

        boolean enLigne = resultat.etat == Resultat.Etat.SUCCES
                && resultat.donnees != null
                && "ok".equalsIgnoreCase(resultat.donnees.getStatut());
        chipServeur.setText(enLigne ? R.string.server_online : R.string.server_offline);
        chipServeur.setChipBackgroundColor(ColorStateList.valueOf(getColor(
                enLigne ? R.color.safe : R.color.danger)));
        chipServeur.setTextColor(getColor(R.color.on_primary));
        chipServeur.setContentDescription(enLigne
                ? getString(R.string.server_online)
                : getString(R.string.server_offline)
                        + (resultat.message == null ? "" : ": " + resultat.message));
    }

    private void collerDepuisPressePapiers() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData contenu = clipboard == null ? null : clipboard.getPrimaryClip();
        if (contenu == null || contenu.getItemCount() == 0) {
            messageInput.setError(getString(R.string.clipboard_empty));
            return;
        }

        CharSequence texte = contenu.getItemAt(0).coerceToText(this);
        messageInput.setText(texte);
        messageInput.setSelection(messageInput.getText().length());
        messageInput.setError(null);
        viewModel.effacerErreur();
    }

    private void actualiserCompteur(int longueur) {
        messageCounter.setText(getString(R.string.message_counter, longueur));
    }

    private void remplirExemple(int ressourceTexte) {
        messageInput.setText(ressourceTexte);
        messageInput.setSelection(messageInput.getText().length());
        messageInput.setError(null);
        viewModel.effacerErreur();
    }

    private void ouvrirDocumentTp() {
        try {
            File dossier = new File(getCacheDir(), "documents");
            if (!dossier.exists() && !dossier.mkdirs()) {
                throw new java.io.IOException("Impossible de creer le dossier du document");
            }

            File pdf = new File(dossier, "REPONSES_TP_FINAL_DOUKNA_ISRAEL_SALEM.pdf");
            try (InputStream source = getAssets().open("REPONSES_TP_FINAL_DOUKNA_ISRAEL_SALEM.pdf");
                 FileOutputStream destination = new FileOutputStream(pdf)) {
                byte[] tampon = new byte[8192];
                int taille;
                while ((taille = source.read(tampon)) != -1) {
                    destination.write(tampon, 0, taille);
                }
            }

            Uri uri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    pdf);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, getString(R.string.menu_document)));
        } catch (Exception exception) {
            errorMessage.setText("Impossible d’ouvrir le document PDF.");
            errorMessage.setVisibility(View.VISIBLE);
        }
    }

    private void lancerAnalyse() {
        analyseStartTime = SystemClock.elapsedRealtime();
        viewModel.lancerAnalyse(messageInput.getText().toString());
    }

    private void afficherChargement(Boolean enCours) {
        boolean loading = Boolean.TRUE.equals(enCours);
        loadingIndicator.setVisibility(loading ? View.VISIBLE : View.GONE);
        analyseButton.setEnabled(!loading);
    }

    private void afficherErreur(String message) {
        boolean visible = message != null && !message.isEmpty();
        errorMessage.setText(visible ? message : "");
        errorMessage.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (visible) {
            resultPanel.setVisibility(View.GONE);
            analyseStartTime = -1L;
        }
    }

    private void afficherResultat(Analyse analyse) {
        if (analyse == null) {
            resultPanel.setVisibility(View.GONE);
            return;
        }

        boolean spam = analyse.getResultat().isSpam();
        resultLabel.setText(spam ? R.string.result_spam : R.string.result_ham);
        resultLabel.setTextColor(getColor(spam ? R.color.danger : R.color.safe));
        int confiance = analyse.getResultat().getConfiance();
        resultConfidence.setText(getString(R.string.result_confidence, confiance));
        confidenceBar.setProgressCompat(confiance, true);
        confidenceBar.setIndicatorColor(getColor(spam ? R.color.danger : R.color.safe));
        resultAdvice.setText(spam ? R.string.result_advice_spam : R.string.result_advice_ham);
        resultPanel.setCardBackgroundColor(getColor(
                spam ? R.color.spam_container : R.color.ham_container));
        resultPanel.setStrokeColor(getColor(spam ? R.color.danger : R.color.safe));
        NumberFormat pourcentage = NumberFormat.getPercentInstance(Locale.getDefault());
        pourcentage.setMaximumFractionDigits(1);
        resultProbability.setText(getString(
                R.string.spam_probability, pourcentage.format(analyse.getResultat().getProbabiliteSpam())));
        if (analyseStartTime >= 0L) {
            long dureeMillis = SystemClock.elapsedRealtime() - analyseStartTime;
            resultDuration.setText(getString(R.string.result_duration, dureeMillis));
            resultDuration.setVisibility(View.VISIBLE);
        } else {
            resultDuration.setVisibility(View.GONE);
        }
        analyseStartTime = -1L;
        resultPanel.setVisibility(View.VISIBLE);
    }
}
