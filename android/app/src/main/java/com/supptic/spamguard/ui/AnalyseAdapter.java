package com.supptic.spamguard.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.supptic.spamguard.R;
import com.supptic.spamguard.model.Analyse;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnalyseAdapter extends ListAdapter<Analyse, AnalyseAdapter.AnalyseViewHolder> {
    private static final DiffUtil.ItemCallback<Analyse> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Analyse>() {
                @Override
                public boolean areItemsTheSame(@NonNull Analyse oldItem, @NonNull Analyse newItem) {
                    return oldItem == newItem;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Analyse oldItem, @NonNull Analyse newItem) {
                    return oldItem == newItem;
                }
            };

    public AnalyseAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public AnalyseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analyse, parent, false);
        return new AnalyseViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull AnalyseViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class AnalyseViewHolder extends RecyclerView.ViewHolder {
        private final ImageView icone;
        private final TextView message;
        private final TextView verdict;
        private final TextView heure;
        private final TextView confiance;

        AnalyseViewHolder(@NonNull View itemView) {
            super(itemView);
            icone = itemView.findViewById(R.id.analyse_icone);
            message = itemView.findViewById(R.id.analyse_message);
            verdict = itemView.findViewById(R.id.analyse_verdict);
            heure = itemView.findViewById(R.id.analyse_heure);
            confiance = itemView.findViewById(R.id.analyse_confiance);
        }

        void bind(Analyse analyse) {
            boolean spam = analyse.getResultat().isSpam();
            int couleur = ContextCompat.getColor(
                    itemView.getContext(), spam ? R.color.spam_red : R.color.ham_green);
            icone.setImageResource(spam ? R.drawable.ic_spam : R.drawable.ic_ham);
            ViewCompat.setBackgroundTintList(icone, ColorStateList.valueOf(couleur));
            ImageViewCompat.setImageTintList(
                    icone,
                    ColorStateList.valueOf(ContextCompat.getColor(itemView.getContext(), R.color.white)));

            verdict.setText(spam ? R.string.result_spam : R.string.result_ham);
            message.setText(analyse.getTexte());
            heure.setText(new SimpleDateFormat("HH:mm", Locale.getDefault())
                    .format(new Date(analyse.getHorodatageMillis())));

            double probabiliteSpam = analyse.getResultat().getProbabiliteSpam();
            double probabiliteVerdict = spam ? probabiliteSpam : 1.0 - probabiliteSpam;
            NumberFormat formatPourcentage = NumberFormat.getPercentInstance(Locale.getDefault());
            formatPourcentage.setMaximumFractionDigits(1);
            confiance.setText(formatPourcentage.format(probabiliteVerdict));
        }
    }
}
