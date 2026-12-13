package com.plagiarism.util;

import com.plagiarism.model.Doc;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Corpus TF-IDF weighted cosine similarity; no AI API or external service. */
public final class TfidfCosine {
    private TfidfCosine() { }

    /** IDF = log((N + 1)/(document frequency + 1)) + 1, with raw-count TF. */
    public static double[][] compareAll(List<Doc> docs) {
        int n = docs.size();
        Map<String,Integer> df = new HashMap<>();
        for (Doc doc : docs) for (String word : doc.frequencies().keySet()) df.merge(word, 1, Integer::sum);
        Map<String,Double> idf = new HashMap<>();
        for (var e : df.entrySet()) idf.put(e.getKey(), Math.log((n + 1.0) / (e.getValue() + 1)) + 1.0);
        double[] norm = new double[n];
        for (int i = 0; i < n; i++) {
            double squareSum = 0;
            for (var e : docs.get(i).frequencies().entrySet()) {
                double w = e.getValue() * idf.get(e.getKey());
                squareSum += w * w;
            }
            norm[i] = Math.sqrt(squareSum);
        }
        double[][] scores = new double[n][n];
        for (int i = 0; i < n; i++) {
            scores[i][i] = norm[i] > 0 ? 100.0 : 0.0;
            for (int j = i + 1; j < n; j++) {
                double dot = 0;
                Map<String,Integer> a = docs.get(i).frequencies();
                Map<String,Integer> b = docs.get(j).frequencies();
                for (var e : a.entrySet()) {
                    Integer countB = b.get(e.getKey());
                    if (countB != null) {
                        double weight = idf.get(e.getKey());
                        dot += e.getValue() * countB * weight * weight;
                    }
                }
                double raw = norm[i] == 0 || norm[j] == 0 ? 0 : 100.0 * dot / (norm[i] * norm[j]);
                double rounded = Math.round(Math.min(100, Math.max(0, raw)) * 100.0) / 100.0;
                scores[i][j] = scores[j][i] = rounded;
            }
        }
        return scores;
    }
}
