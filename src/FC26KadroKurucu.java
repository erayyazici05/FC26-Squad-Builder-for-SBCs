import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FC26KadroKurucu {

    public static void main(String[] args) {
        List<Oyuncu> tumOyuncular = csvdenOyuncularıOku();

        if (tumOyuncular.isEmpty()) {
            System.out.println("CSV'den oyuncu yüklenemedi!");
            return;
        }
        System.out.println("Toplam " + tumOyuncular.size() + " oyuncu yüklendi.\n");

        Scanner sc = new Scanner(System.in);

        System.out.println("=== FC 26 SQUAD BUILDING CHALLENGE ===");
        System.out.println("Boş bırakmak için direkt Enter'a bas.\n");

        System.out.print("Minimum ortalama overall (örn. 85): ");
        int minOrtalama = okuInt(sc, 0);

        System.out.print("Aynı ligden maksimum oyuncu (örn. 3): ");
        int maxAyniLig = okuInt(sc, 11);

        System.out.print("Aynı ülkeden maksimum oyuncu (örn. 4): ");
        int maxAyniUlke = okuInt(sc, 11);

        System.out.print("Aynı kulüpten maksimum oyuncu (örn. 2): ");
        int maxAyniKulup = okuInt(sc, 11);

        System.out.print("Hedef minimum kimya (örn. 25): ");
        int hedefKimya = okuInt(sc, 0);

        System.out.print("Zorunlu lig (örn. Premier League): ");
        String zorunluLig = sc.nextLine().trim();

        System.out.print("Zorunlu ülke (örn. Brazil): ");
        String zorunluUlke = sc.nextLine().trim();

        System.out.print("Zorunlu kulüp (örn. Liverpool): ");
        String zorunluKulup = sc.nextLine().trim();

        sc.close();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("100.000 deneme ile en iyi kadro aranıyor...");

        Kadro enIyiKadro = null;
        int enYuksekKimya = -1;

        Random rnd = new Random();

        for (int deneme = 0; deneme < 150000; deneme++) {
            Kadro kadro = new Kadro(); 

            Oyuncu gk = rastgeleOyuncu(tumOyuncular, "GK", rnd);
            if (gk == null) continue;
            kadro.oyuncuyuEkle(gk);

            for (int i = 0; i < 10; i++) {
                String[] pozisyonlar = {"DEF", "DEF", "DEF", "DEF", "MID", "MID", "MID", "FWD", "FWD", "FWD"};
                Oyuncu o = rastgeleOyuncu(tumOyuncular, pozisyonlar[i], rnd);
                if (o != null) kadro.oyuncuyuEkle(o);
            }

            if (!kadro.kadroTamamlandiMi()) continue;

            List<Oyuncu> liste = kadro.getOyuncular();

            // Ortalama overall kontrol
            double ort = liste.stream().mapToInt(Oyuncu::getOverall).average().orElse(0);
            if (minOrtalama > 0 && ort < minOrtalama) continue;

            // Aynı lig/ülke/kulüp kontrol
            if (!sayiKontrol(liste, Oyuncu::getLig, maxAyniLig)) continue;
            if (!sayiKontrol(liste, Oyuncu::getUlke, maxAyniUlke)) continue;
            if (!sayiKontrol(liste, Oyuncu::getKulup, maxAyniKulup)) continue;

            // Zorunlu şartlar
            if (!zorunluLig.isEmpty() && liste.stream().noneMatch(o -> o.getLig().equalsIgnoreCase(zorunluLig))) continue;
            if (!zorunluUlke.isEmpty() && liste.stream().noneMatch(o -> o.getUlke().equalsIgnoreCase(zorunluUlke))) continue;
            if (!zorunluKulup.isEmpty() && liste.stream().noneMatch(o -> o.getKulup().equalsIgnoreCase(zorunluKulup))) continue;

            int kimya = kadro.kimyaHesapla();

            if (kimya >= hedefKimya && kimya > enYuksekKimya) {
                enYuksekKimya = kimya;
                enIyiKadro = kadro;
            }
        }

        System.out.println("=".repeat(60));
        if (enIyiKadro != null) {
            System.out.println("EN İYİ KADRO BULUNDU!");
            System.out.println("Kimya: " + enYuksekKimya + "/33");
            System.out.println("Ortalama OVR: " + String.format("%.2f", 
                enIyiKadro.getOyuncular().stream().mapToInt(Oyuncu::getOverall).average().orElse(0)));
            System.out.println("\n" + enIyiKadro);
        } else {
            System.out.println("Belirtilen kriterlere uygun kadro bulunamadı.");
        }
    }
    

    private static List<Oyuncu> csvdenOyuncularıOku() {
        List<Oyuncu> list = new ArrayList<>();
        InputStream is = FC26KadroKurucu.class.getClassLoader().getResourceAsStream("oyuncular.csv");
        if (is == null) {
            System.out.println("HATA: oyuncular.csv src klasöründe yok!");
            return list;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            boolean ilk = true;
            while ((line = br.readLine()) != null) {
                if (ilk) { ilk = false; continue; }
                String[] p = line.split(",", 7);
                if (p.length < 6) continue;
                try {
                    list.add(new Oyuncu(p[0].trim(), p[1].trim(),
                            Integer.parseInt(p[2].trim()), p[3].trim(), p[4].trim(), p[5].trim()));
                } catch (Exception ignored) {}
            }
        } catch (IOException e) { e.printStackTrace(); }
        return list;
    }

    private static Oyuncu rastgeleOyuncu(List<Oyuncu> liste, String poz, Random rnd) {
        List<Oyuncu> uygun = new ArrayList<>();
        for (Oyuncu o : liste) if (o.getPozisyon().equals(poz)) uygun.add(o);
        return uygun.isEmpty() ? null : uygun.get(rnd.nextInt(uygun.size()));
    }

    private static boolean sayiKontrol(List<Oyuncu> kadro, java.util.function.Function<Oyuncu,String> f, int max) {
        Map<String,Integer> m = new HashMap<>();
        for (Oyuncu o : kadro) {
            String k = f.apply(o);
            m.put(k, m.getOrDefault(k,0)+1);
            if (m.get(k) > max) return false;
        }
        return true;
    }

    private static int okuInt(Scanner sc, int varsayilan) {
        String s = sc.nextLine().trim();
        try {
            return s.isEmpty() ? varsayilan : Integer.parseInt(s);
        } catch (Exception e) {
            return varsayilan;
        }
    }
}