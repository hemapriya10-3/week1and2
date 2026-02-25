package problem4;

import java.util.*;

/**
 * Problem 4: Plagiarism Detection System
 * 
 * Uses n-gram hashing to detect plagiarism by comparing documents
 * against a database of previous essays.
 */
public class PlagiarismDetector {
    private final HashMap<String, Set<String>> ngramToDocuments;  // n-gram → documents
    private final HashMap<String, String> documentContent;        // document ID → content
    private final int ngramSize;
    
    public PlagiarismDetector(int ngramSize) {
        this.ngramToDocuments = new HashMap<>();
        this.documentContent = new HashMap<>();
        this.ngramSize = ngramSize;
    }
    
    /**
     * Add document to the database
     */
    public void addDocument(String documentId, String content) {
        documentContent.put(documentId, content);
        
        // Extract n-grams
        Set<String> ngrams = extractNgrams(content);
        
        // Add to index
        for (String ngram : ngrams) {
            ngramToDocuments.computeIfAbsent(ngram, k -> new HashSet<>())
                .add(documentId);
        }
    }
    
    /**
     * Extract n-grams from text
     */
    private Set<String> extractNgrams(String text) {
        Set<String> ngrams = new HashSet<>();
        String[] words = text.toLowerCase()
            .replaceAll("[^a-z0-9\\s]", "")
            .split("\\s+");
        
        for (int i = 0; i <= words.length - ngramSize; i++) {
            StringBuilder ngram = new StringBuilder();
            for (int j = 0; j < ngramSize; j++) {
                if (j > 0) ngram.append(" ");
                ngram.append(words[i + j]);
            }
            ngrams.add(ngram.toString());
        }
        
        return ngrams;
    }
    
    /**
     * Analyze document for plagiarism
     */
    public AnalysisResult analyzeDocument(String documentId, String content) {
        Set<String> queryngrams = extractNgrams(content);
        Map<String, Integer> matchCount = new HashMap<>();
        
        // Find matches with each document in database
        for (String ngram : queryngrams) {
            Set<String> matchingDocs = ngramToDocuments.get(ngram);
            if (matchingDocs != null) {
                for (String doc : matchingDocs) {
                    matchCount.merge(doc, 1, Integer::sum);
                }
            }
        }
        
        // Create result
        AnalysisResult result = new AnalysisResult(documentId, queryngrams.size());
        
        // Calculate similarities
        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {
            String matchedDoc = entry.getKey();
            int matchingNgrams = entry.getValue();
            
            Set<String> originalNgrams = extractNgrams(documentContent.get(matchedDoc));
            double similarity = (double) matchingNgrams / Math.max(queryngrams.size(), originalNgrams.size()) * 100;
            
            result.addMatch(new Match(matchedDoc, matchingNgrams, similarity));
        }
        
        // Sort by similarity descending
        result.sortMatches();
        
        return result;
    }
    
    /**
     * Get all documents in database
     */
    public Set<String> getAllDocuments() {
        return documentContent.keySet();
    }
    
    /**
     * Analysis result class
     */
    public static class AnalysisResult {
        public String analyzedDocumentId;
        public int extractedNgrams;
        public List<Match> matches;
        
        public AnalysisResult(String documentId, int ngrams) {
            this.analyzedDocumentId = documentId;
            this.extractedNgrams = ngrams;
            this.matches = new ArrayList<>();
        }
        
        public void addMatch(Match match) {
            matches.add(match);
        }
        
        public void sortMatches() {
            matches.sort((a, b) -> Double.compare(b.similarity, a.similarity));
        }
        
        public boolean isPlagiarismDetected() {
            return !matches.isEmpty() && matches.get(0).similarity >= 70.0;
        }
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Document: ").append(analyzedDocumentId).append("\n");
            sb.append("Extracted N-grams: ").append(extractedNgrams).append("\n\n");
            
            for (Match match : matches) {
                sb.append(String.format("  %s: %d matching n-grams, Similarity: %.1f%%",
                    match.documentId, match.matchingNgrams, match.similarity));
                if (match.similarity >= 70.0) {
                    sb.append(" ⚠️ PLAGIARISM DETECTED");
                } else if (match.similarity >= 40.0) {
                    sb.append(" ⚠️ SUSPICIOUS");
                }
                sb.append("\n");
            }
            
            return sb.toString();
        }
    }
    
    /**
     * Match information
     */
    public static class Match {
        public String documentId;
        public int matchingNgrams;
        public double similarity;
        
        public Match(String documentId, int matchingNgrams, double similarity) {
            this.documentId = documentId;
            this.matchingNgrams = matchingNgrams;
            this.similarity = similarity;
        }
    }
}
