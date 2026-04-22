import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;

public class Kadro {
	private List<Oyuncu> oyuncular;
	public Map<String, Integer> pozisyonSayisi;
	
	public Kadro() {
		this.oyuncular = new ArrayList<>();
		this.pozisyonSayisi = new HashMap<>();
		pozisyonSayisi.put("GK", 1);
        pozisyonSayisi.put("DEF", 4);
        pozisyonSayisi.put("MID", 3);
        pozisyonSayisi.put("FWD", 3);
    }
   
	public void oyuncuyuEkle(Oyuncu oyuncu) {
		oyuncular.add(oyuncu);
	}
	public List<Oyuncu> getOyuncular() {
		return new ArrayList<>(oyuncular);
	}
	public int kimyaHesapla() {
        if (oyuncular.isEmpty()) return 0;
        
        Map<String, Integer> ligSayilari = oyuncular.stream()
        		.collect(Collectors.groupingBy(Oyuncu :: getLig, Collectors.summingInt(e -> 1)));
        Map<String, Integer> ulkeSayilari = oyuncular.stream()
        		.collect(Collectors.groupingBy(Oyuncu :: getUlke, Collectors.summingInt(e -> 1)));
        Map<String, Integer> kulupSayilari = oyuncular.stream()
        		.collect(Collectors.groupingBy(Oyuncu :: getKulup, Collectors.summingInt(e -> 1)));
        
        int toplamKimya = 0;
        
        for (Oyuncu o : oyuncular) {
        	int ligBonus = ligBonusHesapla(ligSayilari.getOrDefault(o.getLig(), 0));
            int ulkeBonus = ulkeBonusHesapla(ulkeSayilari.getOrDefault(o.getUlke(), 0));
            int kulupBonus = kulupBonusHesapla(kulupSayilari.getOrDefault(o.getKulup(), 0));
            toplamKimya += ligBonus + ulkeBonus + kulupBonus;
        }
        return Math.min(toplamKimya, 33);
	}
	
	private int ligBonusHesapla(int sayi) {
		if (sayi >= 8) return 3;
		if (sayi >= 5) return 2;
		if (sayi >= 3) return 1;
		return 0;
	}
	
	private int ulkeBonusHesapla(int sayi) {
		if (sayi >= 8) return 3;
		if (sayi >= 5) return 2;
		if (sayi >= 2) return 1;
		return 0;
	}
	
	private int kulupBonusHesapla(int sayi) {
		if (sayi >= 7) return 3;
		if (sayi >= 4) return 2;
		if (sayi >= 2) return 1;
		return 0;
	}
	
	public boolean kadroTamamlandiMi() {
		Map<String, Integer> sayim = new HashMap<>();
		for (Oyuncu o : oyuncular) {
			sayim.put(o.getPozisyon(), sayim.getOrDefault(o.getPozisyon(), 0) + 1);
		}
		for (Map.Entry<String, Integer> entry : pozisyonSayisi.entrySet()) {
			if (sayim.getOrDefault(entry.getKey(), 0) < entry.getValue()) {
				return false;
			}
		}
		return true;
	}   
	
	@Override
	public String toString() {
        String kadroStr = "Kadro: " + oyuncular.stream().map(Oyuncu::toString).collect(Collectors.joining(", "));
        int kimya = kimyaHesapla();
        return kadroStr + "\nKimya: " + kimya + "/33";
    }
}
