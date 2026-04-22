import java.util.Map;

public class Oyuncu {
	private String ad;
    private String pozisyon; 
    private int overall; 
    private String lig;
    private String ulke; 
    private String kulup;
    
    public Oyuncu(String ad, String pozisyon, int overall, String lig, String ulke, String kulup) {
    	this.ad = ad;
    	this.pozisyon = pozisyon;
    	this.overall = overall;
    	this.lig = lig;
    	this.ulke = ulke;
    	this.kulup = kulup;    	
    }

    public String getAd() {
    	return ad;
    }
    public String getPozisyon() {
    	return pozisyon;
    }
    public int getOverall() {
    	return overall;
    }
    public String getLig() {
    	return lig;
    }
    public String getUlke() {
    	return ulke;
    }
    public String getKulup() {
    	return kulup;
    }
    
    public int kimyaBaglantisi( Oyuncu diger ) {
    	int baglantı = 0;
    	if(lig.equals(diger.getLig())) baglantı += 1;
    	if(ulke.equals(diger.getUlke())) baglantı += 1;
    	if(kulup.equals(diger.getKulup())) baglantı += 1;
    	return Math.min(baglantı, 3);
    }

    public double uygunlukSkoru(String hedefPozisyon, Map<String, String> sbcKriterleri) {
    	double skor = overall * 0.6;
 
    	if (pozisyon.equals(hedefPozisyon)) {
    		skor += 20;
    	} else if (pozisyonUyumluMu(hedefPozisyon)) {
    		skor += 10;
    	}
    	
    	if (sbcKriterleri.containsKey("lig") && lig.equals(sbcKriterleri.get("lig"))) {
    		skor += 15;
    	}
    	if (sbcKriterleri.containsKey("ulke") && ulke.equals(sbcKriterleri.get("ulke"))) {
    		skor += 15;
    	}
    	return skor;
    }
    
    public boolean pozisyonUyumluMu(String hedef) {
    	return (pozisyon.equals("DEF") && hedef.equals("MID")) ||
               (pozisyon.equals("MID") && hedef.equals("DEF")) ||
               (pozisyon.equals("MID") && hedef.equals("FWD")) ||
               (pozisyon.equals("FWD") && hedef.equals("MID"));
    }
    @Override
    public String toString() {
        return ad + " (" + pozisyon + ", OVR: " + overall + ", Lig: " + lig + ", Ülke: " + ulke + ", Kulüp: " + kulup + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Oyuncu oyuncu = (Oyuncu) obj;
        return ad.equals(oyuncu.ad);
    }

    @Override
    public int hashCode() {
        return ad.hashCode();
    }
}

