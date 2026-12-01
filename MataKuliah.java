/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author WINDOWS 11
 */
public class MataKuliah {
    String kode;
    String nama;
    int sks;
    int semester;
    String jenis;
    LinkedList<String> prasyarat;
    
    //constructor
    public MataKuliah(String Kode, String Nama, int Sks, int Semester, String Jenis){
        kode = Kode.trim();
        nama = Nama.trim();
        sks = Sks;
        semester = Semester;
        //isi adalah "ganjil" atau "genap" atau "keduanya" khusus skripsi
        jenis = Jenis.trim().toLowerCase();
        prasyarat = new LinkedList<>();
    }
}
