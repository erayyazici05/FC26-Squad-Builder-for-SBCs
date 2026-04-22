import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OtomatikKadroSecici {
	private List<Oyuncu> mevcutOyuncular;
	private Map<String, String> sbcKriterleri;
	
	public OtomatikKadroSecici(List<Oyuncu> mevcutOyuncular, Map<String, String> sbcKriterleri) {
		this.mevcutOyuncular = mevcutOyuncular;
		this.sbcKriterleri = sbcKriterleri;
	}
	
	public Kadro kadroKur() {
		Kadro kadro = new Kadro();
		Map<String, Integer> kalanPozisyonlar = new HashMap<>(kadro.pozisyonSayisi);
		Set<Oyuncu> secilenler = new HashSet<>();
		
	    while (!kadro.kadroTamamlandiMi() &&  !kalanPozisyonlar.isEmpty()) {
	    	// Her pozisyon için en uygun oyuncuyu bul (mevcut kadroya göre kimya dahil)
	    	Oyuncu enIyiOyuncu = null;
			double enYuksekSkor = -1;
			String hedefPozisyon = null;
			
			for (String pozisyon : new ArrayList<>(kalanPozisyonlar.keySet())) {
				if (kalanPozisyonlar.get(pozisyon) > 0) {
					for (Oyuncu aday : mevcutOyuncular) {
						if (!secilenler.contains(aday)) {
							
							Kadro geciciKadro = new Kadro();
							for (Oyuncu mevcut : kadro.getOyuncular()) {
                                geciciKadro.oyuncuyuEkle(mevcut);
                            }
							geciciKadro.oyuncuyuEkle(aday);
							
							//Skor = Uygunluk + Kimya Ağırlığı
							double uygunluk = aday.uygunlukSkoru(pozisyon, sbcKriterleri);
							double kimyaSkor = geciciKadro.kimyaHesapla() * 0.8;
							double toplamSkor = uygunluk + kimyaSkor;
							
							if (toplamSkor > enYuksekSkor) {
								enYuksekSkor = toplamSkor;
								enIyiOyuncu = aday;
								hedefPozisyon = pozisyon;
							}
						}
					}
				}
			}
			
			if (enIyiOyuncu != null) {
				kadro.oyuncuyuEkle(enIyiOyuncu);
				secilenler.add(enIyiOyuncu);
				int kalan = kalanPozisyonlar.get(hedefPozisyon) - 1;
				kalanPozisyonlar.put(hedefPozisyon, kalan);
				if (kalan == 0) {
					kalanPozisyonlar.remove(hedefPozisyon);
				} 
			} else {
				break;
			}
		}
	    return kadro;
	}

}
