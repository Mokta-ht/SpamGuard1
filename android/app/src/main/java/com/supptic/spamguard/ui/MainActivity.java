package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText messageInput;
    private Button analyseButton;
    private ProgressBar loadingIndicator;
    private TextView errorMessage;
    private View resultPanel;
    private TextView resultLabel;
    private TextView resultProbability;
    private AnalyseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        messageInput = findViewById(R.id.message_input);
        analyseButton = findViewById(R.id.analyse_button);
        loadingIndicator = findViewById(R.id.loading_indicator);
        errorMessage = findViewById(R.id.error_message);
        resultPanel = findViewById(R.id.result_panel);
        resultLabel = findViewById(R.id.result_label);
        resultProbability = findViewById(R.id.result_probability);
        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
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
        analyseButton.setOnClickListener(view ->
                viewModel.lancerAnalyse(messageInput.getText().toString()));
        messageInput.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                viewModel.effacerErreur();
            }
        });

        viewModel.getChargement().observe(this, this::afficherChargement);
        viewModel.getErreur().observe(this, this::afficherErreur);
        viewModel.getAnalyse().observe(this, this::afficherResultat);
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
        }
    }

    private void afficherResultat(Analyse analyse) {
        if (analyse == null) {
            resultPanel.setVisibility(View.GONE);
            return;
        }

        boolean spam = analyse.getResultat().isSpam();
        resultLabel.setText(spam ? R.string.result_spam : R.string.result_ham);
        NumberFormat pourcentage = NumberFormat.getPercentInstance(Locale.getDefault());
        pourcentage.setMaximumFractionDigits(1);
        resultProbability.setText(getString(
                R.string.spam_probability, pourcentage.format(analyse.getResultat().getProbabiliteSpam())));
        resultPanel.setVisibility(View.VISIBLE);
    }
}
