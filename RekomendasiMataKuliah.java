/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author WINDOWS 11
 */
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class RekomendasiMataKuliah {
    //cari mata kuliah berdasarkan kodenya
    public static MataKuliah searchMataKuliah(LinkedList<MataKuliah> daftarMK, String kode) {
        Node<MataKuliah> current = daftarMK.head;
        while (current != null) {
            if (current.data.kode.equalsIgnoreCase(kode)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    //Mengurutkan mata kuliah dari semester terkecil ke terbesar pakai selection sort
    public static Node<MataKuliah> selectionSort(Node<MataKuliah> head) {
        if (head == null || head.next == null) {
            return head;
        }

        Node<MataKuliah> current = head;
        while (current != null) {
            Node<MataKuliah> min = current;
            Node<MataKuliah> checker = current.next;

            //Bandingkan min dengan semua node di belakangnya
            while (checker != null) {
                if (checker.data.semester < min.data.semester) {
                    min = checker;
                }
                checker = checker.next;
            }

            //TUkar data MataKuliah jika ditemukan semester yang lebih kecil
            if (min != current) {
                MataKuliah temp = current.data;
                current.data = min.data;
                min.data = temp;
            }

            current = current.next;
        }
        return head;
    }
/////////////////////////////////////////////////////////////bagian baca tulis file/////////////////////////////////////////////////////////
    public static LinkedList<MataKuliah> readMataKuliah(String filePath) {
        LinkedList<MataKuliah> listMK = new LinkedList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                //loncat ke data pertama langsung
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length >= 5) {
                    String kode = parts[0].trim();
                    String nama = parts[1].trim();
                    int sks = Integer.parseInt(parts[2].trim());
                    int semester = Integer.parseInt(parts[3].trim());
                    String jenis = parts[4].trim();
                    
                    listMK.add(new MataKuliah(kode, nama, sks, semester, jenis));
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca " + filePath + ": " + e.getMessage());
        }
        return listMK;
    }

    public static void readPrasyarat(String filePath, LinkedList<MataKuliah> daftarMK) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                //lewati header
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length >= 2) {
                    String kodePrasyarat = parts[0].trim();
                    String kodeMK = parts[1].trim();

                    //Cari mata kuliah tujuannya, lalu tambahkan prasyaratnya
                    MataKuliah mk = searchMataKuliah(daftarMK, kodeMK);
                    if (mk != null && !kodePrasyarat.isEmpty()) {
                        mk.prasyarat.add(kodePrasyarat);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca " + filePath + ": " + e.getMessage());
        }
    }

   ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    public static void prosesRekomendasi(String fileMK, String filePrasyarat, String fileMhs) {
        //1. Baca semua data mata kuliah dan prasyaratnya
        LinkedList<MataKuliah> daftarMK = readMataKuliah(fileMK);
        readPrasyarat(filePrasyarat, daftarMK);

        String semesterBerikutnya = "";
        LinkedList<String> mkLulus = new LinkedList<>();

        //2. Baca file data mahasiswa
        try (BufferedReader br = new BufferedReader(new FileReader(fileMhs))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("semester_berikutnya=")) {
                    semesterBerikutnya = line.replace("semester_berikutnya=", "").trim();
                } else if (line.startsWith("lulus=")) {
                    String dataLulus = line.replace("lulus=", "").trim();
                    if (!dataLulus.isEmpty()) {
                        String[] daftarKode = dataLulus.split(",");
                        for (int i = 0; i < daftarKode.length; i++) {
                            mkLulus.add(daftarKode[i].trim());
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca " + fileMhs + ": " + e.getMessage());
            return;
        }

        LinkedList<MataKuliah> bisaDiambil = new LinkedList<>();
        LinkedList<String> belumBisaDiambil = new LinkedList<>();

        //3. Cek syarat khusus Skripsi 
        boolean semuaMKWajibLulus = true;
        Node<MataKuliah> cekNode = daftarMK.head;
        while (cekNode != null) {
            MataKuliah mk = cekNode.data;
            if (!mk.nama.equalsIgnoreCase("Skripsi") && !mk.kode.equalsIgnoreCase("SKR")) {
                if (!mkLulus.searchPrasyarat(mk.kode)) {
                    semuaMKWajibLulus = false;
                    break;
                }
            }
            cekNode = cekNode.next;
        }

        //4. Periksa setiap mata kuliah satu per satu
        Node<MataKuliah> current = daftarMK.head;
        while (current != null) {
            MataKuliah mk = current.data;

            //skip kalau mahasiswa sudah lulus MK saat ini 
            if (mkLulus.searchPrasyarat(mk.kode)) {
                current = current.next;
                continue;
            }

            //skip kalau bukan MK semester berikutnyanya
            if (!mk.jenis.equalsIgnoreCase(semesterBerikutnya)) {
                current = current.next;
                continue;
            }

            //Cek khusus jika mata kuliahnya adalah Skripsi
            if (mk.nama.equalsIgnoreCase("Skripsi") || mk.kode.equalsIgnoreCase("SKR")) {
                if (!semuaMKWajibLulus) {
                    belumBisaDiambil.add(mk.kode + ": belum lulus semua MK wajib");
                    current = current.next;
                    continue;
                }
            }

            //Cek apakah semua prasyarat mata kuliah ini sudah lulus
            LinkedList<String> prasyaratKurang = new LinkedList<>();
            Node<String> pNode = mk.prasyarat.head;
            while (pNode != null) {
                if (!mkLulus.searchPrasyarat(pNode.data)) {
                    prasyaratKurang.add(pNode.data);
                }
                pNode = pNode.next;
            }

            //Kelompokkan ke daftar bisa diambil atau belum bisa diambil
            if (prasyaratKurang.isEmpty()) {
                bisaDiambil.add(mk);
            } else {
                String alasan = mk.kode + ": belum lulus ";
                Node<String> kurangNode = prasyaratKurang.head;
                while (kurangNode != null) {
                    alasan = alasan + kurangNode.data;
                    if (kurangNode.next != null) {
                        alasan = alasan + ", ";
                    }
                    kurangNode = kurangNode.next;
                }
                belumBisaDiambil.add(alasan);
            }

            current = current.next;
        }

        // 5.Urutkan daftar MK yang bisa diambil berdasarkan semester
        bisaDiambil.head = selectionSort(bisaDiambil.head);
        
        System.out.println("=== HASIL ANALISIS (" + fileMhs + " | Semester: " + semesterBerikutnya.toUpperCase() + ") ===");
        System.out.println("Daftar MK yang bisa diambil:");
        if (bisaDiambil.isEmpty()) {
            System.out.println("- Tidak ada mata kuliah yang dapat diambil.");
        } else {
            int nomor = 1;
            Node<MataKuliah> outNode = bisaDiambil.head;
            while (outNode != null) {
                MataKuliah mk = outNode.data;
                System.out.println(nomor + ". " + mk.kode + " - " + mk.nama + " (" + mk.sks + " SKS)");
                nomor++;
                outNode = outNode.next;
            }
        }

        System.out.println("\nDaftar MK yang belum bisa diambil semester depan:");
        if (belumBisaDiambil.isEmpty()) {
            System.out.println("- Semua MK yang ditawarkan pada semester ini memenuhi syarat.");
        } else {
            Node<String> failNode = belumBisaDiambil.head;
            while (failNode != null) {
                System.out.println(failNode.data);
                failNode = failNode.next;
            }
        }
        System.out.println();
    }

    public static void main(String[] args) {
        prosesRekomendasi("matakuliah.csv", "prasyarat.csv", "mhs_01.txt");
        prosesRekomendasi("matakuliah.csv", "prasyarat.csv", "mhs_02.txt");
        prosesRekomendasi("matakuliah.csv", "prasyarat.csv", "mhs_03.txt");
    }
}