package lv.semti.morphology.Testi;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

import com.google.common.collect.*;
import com.google.common.primitives.Ints;
import lv.semti.morphology.attributes.TagSet;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import lv.semti.morphology.analyzer.*;
import lv.semti.morphology.attributes.AttributeNames;
import lv.semti.morphology.attributes.AttributeValues;
import lv.semti.morphology.corpus.Statistics;

import javax.swing.*;

public class MorphoEvaluate {
	private static Analyzer analyzer;
	public static boolean DONT_PRINT_KNOWN = true;
	public static LinkedHashSet<ProblemDescriptor> knowns = new LinkedHashSet<>(){{
		add(new ProblemDescriptor("B.", "B.", "yp"));
		add(new ProblemDescriptor("J.", "J.", "yp"));
		add(new ProblemDescriptor("P.", "P.", "yp"));
		add(new ProblemDescriptor("BAS", "BAS", "yp"));
		add(new ProblemDescriptor("LiepU", "LiepU", "yp"));

		add(new ProblemDescriptor("Al", "Al", "xf"));
		add(new ProblemDescriptor("Ford", "Ford", "xf"));
		add(new ProblemDescriptor("Huawei", "Huawei", "xf"));
		add(new ProblemDescriptor("Initiatives", "Initiatives", "xf"));		add(new ProblemDescriptor("Hosē", "Hosē", "npm000"));
		add(new ProblemDescriptor("Re", "Re", "xx"));

		add(new ProblemDescriptor("facie", "facie", "xf"));
		add(new ProblemDescriptor("to", "to", "xx"));

		add(new ProblemDescriptor("airBaltic", "airBaltic", "np0000"));
		add(new ProblemDescriptor("Andrē", "Andrē", "npm000"));
		add(new ProblemDescriptor("Džovanni", "Džovanni", "npm000"));
		add(new ProblemDescriptor("Dinaz", "Dinaz", "np0000"));
		add(new ProblemDescriptor("Endrū", "Endrū", "npm000"));
		add(new ProblemDescriptor("Grindeks", "Grindeks", "np0000"));
		add(new ProblemDescriptor("Hosē", "Hosē", "npf000"));
		add(new ProblemDescriptor("Kanje", "Kanje", "npm000"));
		add(new ProblemDescriptor("Mizrahi", "Mizrahi", "np0000"));
		add(new ProblemDescriptor("Papavrami", "Papavrami", "npm000"));
		add(new ProblemDescriptor("Positivus", "Positivus", "np0000"));
		add(new ProblemDescriptor("Rimi", "Rimi", "np0000"));
		add(new ProblemDescriptor("Sanī", "Sanī", "npf000"));

		add(new ProblemDescriptor("Kloja", "Kloja", "npfsn4"));
		add(new ProblemDescriptor("Kūtri", "Kūtris", "npmsa2"));
		add(new ProblemDescriptor("Kūtra", "Kūtris", "npmsg2"));
		add(new ProblemDescriptor("Obama", "Obama", "npmsn4"));
		add(new ProblemDescriptor("Obamu", "Obama", "npmpg4"));
		add(new ProblemDescriptor("Putinu", "Putins", "npmsa1"));
		add(new ProblemDescriptor("Putina", "Putins", "npmsg1"));		add(new ProblemDescriptor("Vestu", "Vests", "npmsa1"));
		add(new ProblemDescriptor("Straujuma", "Straujuma", "npfsn4"));		add(new ProblemDescriptor("Vestu", "Vests", "npmsa1"));
		add(new ProblemDescriptor("Štramu", "Štrams", "npmsa1"));		add(new ProblemDescriptor("Vestu", "Vests", "npmsa1"));
		add(new ProblemDescriptor("Štrams", "Štrams", "npmsn1"));		add(new ProblemDescriptor("Vestu", "Vests", "npmsa1"));
		add(new ProblemDescriptor("Timrots", "Timrots", "npmsn1"));
		add(new ProblemDescriptor("Vesta", "Vests", "npmsg1"));
		add(new ProblemDescriptor("Vests", "Vests", "npmsn1"));

		//add(new ProblemDescriptor("Kuplais", "Kuplais", "amsnyp"));
	}};


	@BeforeClass
	public static void setUpBeforeClass() {
		try {
//			locītājs = new Analyzer("Lexicon.xml", false);
			analyzer = new Analyzer(false);
		} catch(Exception e) {
			e.printStackTrace();
		} 
	}
	
	@Before
	public void defaultsettings() { 
		analyzer.enableVocative = false;
		analyzer.enableDiminutive = false;
		analyzer.enablePrefixes = false;
		analyzer.enableGuessing = false;
		analyzer.enableAllGuesses = false;
		analyzer.searchCompoundWords = false;
    }	
	
	@Test
	public void treebankTests() throws IOException{
		LinkedList<Etalons> etaloni = readVertEtalons("all.txt");
		evaluate(etaloni);
	}
	
	/*@Test
	public void testFile2013May() throws IOException{
		LinkedList<Etalons> etaloni = readCONLLEtalons("morfoetalons.conll");
		evaluate(etaloni);
	}/*

    /**
     * Code from https://stackoverflow.com/questions/7881629/sort-guava-multimap-by-number-of-values answer
     * @return a {@link Multimap} whose entries are sorted by descending frequency
     */
    public Multimap<String, ProblemDescriptor> sortedByDescendingFrequency(Multimap<String, ProblemDescriptor> multimap) {
        return ImmutableMultimap.<String, ProblemDescriptor>builder()
                .orderKeysBy(descendingCountOrdering(multimap.keys()))
                .putAll(multimap)
                .build();
    }

    private static Ordering<String> descendingCountOrdering(final Multiset<String> multiset) {
        return new Ordering<>() {
            @Override
            public int compare(String left, String right) {
                return Ints.compare(multiset.count(right), multiset.count(left));
            }
        };
    }
	
	public void evaluate(LinkedList<Etalons> etalons) {
		PrintWriter out = new PrintWriter(new PrintStream(System.out, true, StandardCharsets.UTF_8));
		
		long startTime = System.currentTimeMillis();
		
		analyzer.defaultSettings();
		analyzer.enableAnalysisCache = true;
		analyzer.enableGuessing = true;
		analyzer.enableVocative = true;

        int first_pos_correct=0;
        int any_pos_correct=0;
        int first_lemma_correct=0;
        int any_lemma_correct=0;
		int first_all_correct = 0;
        int any_all_correct = 0;
		int first_compatible = 0;
		int any_compatible = 0;
		int not_recognized = 0;
		int wrong = 0;
		int oov=0; //out of vocabulary
		int unambiguous=0;
		int unambiguous_lemma=0;
		int ambiguous=0;
		int wfcount=0;
		int ambig_wfcount=0;

		TagSet tags = TagSet.getTagSet();

        Multimap<String, ProblemDescriptor> mistakes_by_lemma = ArrayListMultimap.create();
        Map<String, Integer> oov_frequency = new HashMap<>();
		List<ProblemDescriptor> mistakes = new LinkedList<>();
		List<ProblemDescriptor> capitalization_mistakes = new LinkedList<>();
		
		for (Etalons e : etalons) {
		    if (e.tag.startsWith("np") && !e.lemma.matches("(?U)^\\p{Lu}[\\p{Alnum}-.`]*$")) {
		    	if (!e.lemma.startsWith("airBaltic"))
					capitalization_mistakes.add(new ProblemDescriptor(
							e.wordform, e.lemma, e.tag,
							String.format("Īpašvārda lemma nav ar lielo burtu: %s\t%s", e.lemma, e.id)));
			}

            if (e.tag.startsWith("n") && !e.tag.startsWith("np") && !e.lemma.matches("(?U)^[\\p{Ll}-.]+$"))
                capitalization_mistakes.add(new ProblemDescriptor(
						e.wordform, e.lemma, e.tag,
						String.format("Sugasvārda lemma nav ar mazajiem burtiem: %s\t%s", e.lemma, e.id)));

			Word w = analyzer.analyze(e.wordform);
			AttributeValues etalonaAV = tags.fromTag(e.tag);
			if (!e.tag.equalsIgnoreCase(tags.toTag(etalonaAV))) {
				System.out.printf("Nesavietojams tags vārdam %s : failā '%s', morfostruktūrās '%s' \t\t%s\n", e.wordform, e.tag, tags.toTag(etalonaAV), e.id);
			}
			etalonaAV.removeAttributesForCorpusTest();
			e.tag = tags.toTag(etalonaAV);


			boolean in_voc=false;
			for (Wordform wf : w.wordforms) {
				if (wf.getValue(AttributeNames.i_Guess)==null
						|| wf.isMatchingStrong(AttributeNames.i_Guess, "Nav")
						|| (wf.getValue(AttributeNames.i_Guess).equalsIgnoreCase(AttributeNames.v_Prefix) &&
							wf.isMatchingStrong(AttributeNames.i_Prefix, "ne"))
				) in_voc=true;
			}
			//System.out.printf("%s in vocabulary:%s\n",e.wordform,Boolean.toString(in_voc));
			if (!in_voc) {
				oov++;
				oov_frequency.put(e.wordform, oov_frequency.getOrDefault(e.wordform, 0)+1);
			}
			
			wfcount += w.wordformsCount();
			if (w.wordformsCount() > 1) {
				ambiguous++;
				ambig_wfcount += w.wordformsCount();
			} else unambiguous++;
			
			if (w.isRecognized()) {
				Wordform mainwf = w.wordforms.getFirst();
				double maxEstimate = -1;
				boolean all_lemmas_the_same = true;
				for (Wordform wf : w.wordforms) {  // Paskatamies visus atrastos variantus un ņemam statistiski ticamāko
					//tag += String.format("%s\t%d\n", wf.getDescription(), MorphoServer.statistics.getTicamība(wf));
					wf.removeAttributesForCorpusTest();
					double estimate = Statistics.getStatistics().getEstimate(wf);
					if (estimate > maxEstimate) {
						maxEstimate = estimate;
						mainwf = wf;
					}
					if (! wf.getValue(AttributeNames.i_Lemma).equalsIgnoreCase(mainwf.getValue(AttributeNames.i_Lemma)))
						all_lemmas_the_same = false;
				}
				if (all_lemmas_the_same) unambiguous_lemma++;
				
				if (mainwf.getValue(AttributeNames.i_PartOfSpeech) != null && mainwf.getValue(AttributeNames.i_PartOfSpeech).equalsIgnoreCase(etalonaAV.getValue(AttributeNames.i_PartOfSpeech)))
					first_pos_correct++;
				else {
                    boolean found_pos = false;
                    for (Wordform wf : w.wordforms) {
                        if (wf.getValue(AttributeNames.i_PartOfSpeech) != null && wf.getValue(AttributeNames.i_PartOfSpeech).equalsIgnoreCase(etalonaAV.getValue(AttributeNames.i_PartOfSpeech)))
                            found_pos = true;
                    }
                    if (found_pos) any_pos_correct++;
                }
                if (mainwf.getValue(AttributeNames.i_Lemma).equalsIgnoreCase(e.lemma))
                    first_lemma_correct++;
                else {
                    boolean found_lemma = false;
                    for (Wordform wf : w.wordforms) {
                        if (wf.getValue(AttributeNames.i_Lemma).equalsIgnoreCase(e.lemma)) found_lemma = true;
                    }
                    if (found_lemma) {
                    	any_lemma_correct++;
					} else {
						String mistake_description = String.format("Lemma korpusā %s, analizatoram %s (%s, %s - %s)", e.lemma, mainwf.getValue(AttributeNames.i_Lemma), mainwf.getToken(), e.tag, e.id);
						ProblemDescriptor pd = new ProblemDescriptor(
								e.wordform, e.lemma, e.tag, mistake_description);
						mistakes.add(pd);
						mistakes_by_lemma.put(e.lemma, pd);
					}
                }
				if (mainwf.getValue(AttributeNames.i_Lemma).equalsIgnoreCase(e.lemma) && mainwf.getTag().equalsIgnoreCase(e.tag))
					first_all_correct++;
				if (mainwf.isMatchingWeak(tags.fromTag(e.tag)))
					first_compatible++;
				else {
					boolean found_all_correct = false;
					boolean found_compatible = false;
                    boolean first_output = true;
					StringBuilder output = new StringBuilder();
					for (Wordform wf : w.wordforms) {
						if (wf.getValue(AttributeNames.i_Lemma).equalsIgnoreCase(e.lemma) && wf.getTag().equalsIgnoreCase(e.tag)) found_all_correct = true;
                        if (wf.isMatchingWeak(tags.fromTag(e.tag))) found_compatible = true;

                        if (first_output)
                            output.append("Varianti:\t");
                        else
                            output.append("\t\t\t");
						output.append(wf.getValue(AttributeNames.i_Lemma)).append("\t").append(wf.getTag()).append("\n");
						first_output = false;
					}
					if (found_all_correct) any_all_correct++;
					if (found_compatible) any_compatible++;
					else {
						wrong++;
						String mistake_description = e.tag+"\t"+e.wordform+"\nKorpusā:\t"+e.lemma+"\t"+e.tag+"\t\t(" + e.id + ")\n"+output;
						ProblemDescriptor pd = new ProblemDescriptor(e.wordform, e.lemma, e.tag, mistake_description);
						mistakes.add(pd);
						mistakes_by_lemma.put(e.lemma, pd);
					}
				}	
			} else {
				not_recognized++;
				mistakes.add(new ProblemDescriptor(
						e.wordform, e.lemma, e.tag, "Nav variantu :( \t"+e.wordform+"\t"+e.lemma+"\t"+e.tag+"\t\t"+e.id+"\n"));
			}
		}

		// No AttributeValues.removeAttributesForCorpusTest()
		//out.println("Tagus salīdzinot neņem vērā transitivitāti, apstākļa vārda tipu, īpašības vārda tipu, prievārdu novietojumu");
		if (DONT_PRINT_KNOWN)
		{
			out.println("Šīs zināmās novirzes netiek iekļautas pārskatā (forma, lemma, tags):");
			for (ProblemDescriptor kp : knowns)
				out.println("\t" + kp.form + "\t" + kp.lemma + "\t" + kp.tag);
			out.println();
		}

		List<ProblemDescriptor> sorted_cap = capitalization_mistakes.stream()
				.sorted(Comparator.comparing(a -> a.description)).toList();
        for (ProblemDescriptor mistake : sorted_cap) {
			if (!DONT_PRINT_KNOWN || !knowns.contains(new ProblemDescriptor(mistake.form, mistake.lemma, mistake.tag)))
            	out.println(mistake.description);
        }
//		Collections.sort(mistakes);
//		for (String mistake:mistakes){
//			izeja.println(mistake);
//		}
		int limit_differences = 1;
        int singletons = 0;
		for (String key : sortedByDescendingFrequency(mistakes_by_lemma).keySet()) {
            Collection<ProblemDescriptor> list = mistakes_by_lemma.get(key);
            if (list.size()<limit_differences) {
                singletons++;
                continue;
            }
            out.printf("%s : %d atšķirības\n", key, list.size());
			List<ProblemDescriptor> sorted_mistakes = list.stream()
					.sorted(Comparator.comparing(a -> a.description)).toList();
			for (ProblemDescriptor mistake : sorted_mistakes)
				if (!DONT_PRINT_KNOWN || !knowns.contains(new ProblemDescriptor(mistake.form, mistake.lemma, mistake.tag)))
					out.println(mistake.description);
        }
		if (singletons > 0) out.printf(".... un %d izolētas atšķirības\n", singletons);

		LinkedHashMap<String, Integer> most_common_oov = new LinkedHashMap<>();
		oov_frequency.entrySet()
				.stream()
				.sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
				.forEachOrdered(x -> most_common_oov.put(x.getKey(), x.getValue()));

		int top_oov_words = 100;
		out.printf("%d biežākie vārdi, kas nav leksikonā:", top_oov_words);
		most_common_oov.entrySet()
				.stream()
				.limit(top_oov_words)
				.forEachOrdered(e -> out.printf("\t%s : %d\n", e.getKey(), e.getValue()));
		
		long endTime = System.currentTimeMillis();
		long spentTime = endTime - startTime;
		out.flush();
		
		System.out.printf("Etalona pārbaude (ar ieslēgtu ķešošanu): pagāja %d ms\n%d pieprasījumi sekundē\n", spentTime, etalons.size()* 1000L /spentTime);
		System.out.print("\nAnalīzes rezultāti: (pirmais/kandidāti)\n");
		System.out.printf("\tViss pareizi:\t%4.1f%% / %4.1f%%\t%6d\t%6d\tpaliek %5d\n", first_all_correct*100.0/etalons.size(), (first_all_correct+any_all_correct)*100.0/etalons.size(), first_all_correct, any_all_correct, etalons.size()-first_all_correct-any_all_correct);
        System.out.printf("\tLemma pareiza:\t%4.1f%% / %4.1f%%\t%6d\t%6d\tpaliek %5d\n", first_lemma_correct*100.0/etalons.size(), (first_lemma_correct+any_lemma_correct)*100.0/etalons.size(), first_lemma_correct, any_lemma_correct, etalons.size()-first_lemma_correct-any_lemma_correct);
		System.out.printf("\tTags der:    \t%4.1f%% / %4.1f%%\t%6d\t%6d\tpaliek %5d\n", first_compatible*100.0/etalons.size(), (first_compatible+any_compatible)*100.0/etalons.size(), first_compatible, any_compatible, etalons.size()-first_compatible-any_compatible);
		System.out.printf("\tVarianti neder:\t%4.1f%%\t%6d\n", wrong*100.0/etalons.size(), wrong);
		System.out.printf("\tNeatpazīti:    \t%4.1f%%\t%6d\n", not_recognized*100.0/etalons.size(), not_recognized);
        System.out.printf("\tPareizs POS:\t%4.1f%% / %4.1f%%\t%6d\t%6d\tpaliek %5d\n", first_pos_correct*100.0/etalons.size(), (any_pos_correct+first_pos_correct)*100.0/etalons.size(), first_pos_correct, any_pos_correct, etalons.size()-first_pos_correct-any_pos_correct);
		System.out.print("\nEtalons uz 2.202603.0 relīzi: Viss pareizi 79.7%%/97.1%%, Lemma pareiza 95.5%%/99.8%%, Tags der 81.5%%/99.5%%, Varianti neder 0.4%%\n");
		System.out.print("\nEtalons uz      2.5.0 relīzi: Viss pareizi 81.9%%/96.0%%, Lemma pareiza 96.7%%/99.6%%, Tags der 84.3%%/99.3%%, Nav vārdnīcā 2.1%%\n");
		System.out.print("\nEtalons uz      2.3.0 relīzi: Viss pareizi 80.4%%/96.2%%, Lemma pareiza 95.4%%/99.6%%, Tags der 82.6%%/99.3%%, Nav vārdnīcā 2.2%%\n");
		System.out.print("\nEtalons uz      2.2.8 relīzi: Viss pareizi 81.2%%/96.1%%, Lemma pareiza 95.4%%/99.6%%, Tags der 83.5%%/99.2%%, Nav vārdnīcā 2.1%%\n");
//		System.out.print("\nEtalons uz      2.2.7 relīzi: Viss pareizi 81.0%%/96.0%%, Lemma pareiza 95.4%%/99.6%%, Tags der 83.4%%/99.2%%, Nav vārdnīcā 2.2%%\n");
//		System.out.print("\nEtalons uz      2.2.1 relīzi: Viss pareizi 78.5%%/90.2%%, Lemma pareiza 94.6%%/99.1%%, Tags der 83.0%%/98.9%%, Nav vārdnīcā 3.4%%\n");

		
		System.out.print("\nStatistika:\n");
		System.out.printf("\tKopā vārdlietojumi:\t\t\t%6d\n", etalons.size());
		System.out.printf("\tNav vārdnīcā:\t\t%4.1f%%\t%6d\n", oov*100.0/etalons.size(), oov);
		System.out.printf("\tDaudznozīmīgi:\t\t%4.1f%%\t%6d\n", ambiguous*100.0/(unambiguous+ambiguous), ambiguous);
		System.out.printf("\tViennozīmīgi:\t\t%4.1f%%\t%6d\n", unambiguous*100.0/(unambiguous+ambiguous), unambiguous);
		System.out.printf("\tViennozīmīga pamatforma:\t\t%4.1f%%\t%6d\n", unambiguous_lemma*100.0/(unambiguous+ambiguous), unambiguous_lemma);
		System.out.printf("\tVariantu skaits:\t%4.2f\n", wfcount*1.0/(unambiguous+ambiguous));
		System.out.printf("\tVariantu skaits tiem, kas daudznozīmīgi:\t%4.2f\n", ambig_wfcount*1.0/ambiguous);
		
	}

	private LinkedList<Etalons> readVertEtalons(String filename)
			throws IOException {
		BufferedReader ieeja;
		String rinda;
		ieeja = new BufferedReader(
				new InputStreamReader(getClass().getClassLoader().getResourceAsStream(filename), "UTF-8"));
		
		LinkedList<Etalons> etaloni = new LinkedList<>();
		
		while ((rinda = ieeja.readLine()) != null) {
			if (rinda.contains("<s>") || rinda.contains("</s>") || rinda.equalsIgnoreCase("<g />") || rinda.isEmpty()) continue;
			etaloni.add(Etalons.loadVert(rinda));
		}		
		ieeja.close();
		
		return etaloni;
	}

	private LinkedList<Etalons> readCONLLEtalons(String filename) throws IOException {
		BufferedReader ieeja;
		String rinda;
		ieeja = new BufferedReader(
				new InputStreamReader(getClass().getClassLoader().getResourceAsStream(filename), "UTF-8"));
		
		LinkedList<Etalons> etaloni = new LinkedList<>();
		
		while ((rinda = ieeja.readLine()) != null) {
			if (rinda.contains("<s>") || rinda.contains("</s>") || rinda.isEmpty()) continue;
			etaloni.add(Etalons.loadCONLL(rinda));
		}		
		ieeja.close();
		
		return etaloni;	}


	public static class Etalons {
		String wordform;
		String lemma;
		String tag;
		String id;
		
		static Etalons loadVert(String rinda) {
			Etalons etalons = new Etalons();
			String[] parse = rinda.split("\t");
			etalons.wordform = parse[0];			
			etalons.tag = parse[1];
			etalons.lemma = parse[2];
			if (parse.length > 3) etalons.id = parse[3]; //some but not all vert files will have a 4th row containing the ID of the word in corpus
			return etalons;
		}

		static Etalons loadCONLL(String rinda) {
			Etalons etalons = new Etalons();
			String[] parse = rinda.split("\t");
			etalons.wordform = parse[1].replace('_', ' ');
			etalons.lemma = parse[2].replace('_', ' ');
			etalons.tag = parse[4];
			return etalons;
		}
	}

	public static class ProblemDescriptor
	{
		public String form;
		public String lemma;
		public String tag;
		public String description;

		public ProblemDescriptor(String form, String lemma, String tag)
		{
			this.form = form;
			this.lemma = lemma;
			this.tag = tag;
		}

		public ProblemDescriptor(String form, String lemma, String tag, String description)
		{
			this.form = form;
			this.lemma = lemma;
			this.tag = tag;
			this.description = description;
		}

		@Override
		public boolean equals(Object other)
		{
			if (!Objects.equals(other.getClass(), this.getClass()))
				return false;
			return Objects.equals(form, ((ProblemDescriptor)other).form)
					&& Objects.equals(lemma, ((ProblemDescriptor)other).lemma)
					&& Objects.equals(tag, ((ProblemDescriptor)other).tag)
					&& Objects.equals(description, ((ProblemDescriptor)other).description);
		}

		public boolean equalsWithoutDesc(ProblemDescriptor other)
		{
			return Objects.equals(form, other.form)
					&& Objects.equals(lemma, other.lemma)
					&& Objects.equals(tag, other.tag);
		}

		@Override
		public int hashCode()
		{
			return 342 * (form == null ? 1 : form.hashCode())
					+ 5043 * (lemma == null ? 23 : lemma.hashCode())
					+ 3749 * (tag == null ? 871 : tag.hashCode());
		}
	}
	
}
