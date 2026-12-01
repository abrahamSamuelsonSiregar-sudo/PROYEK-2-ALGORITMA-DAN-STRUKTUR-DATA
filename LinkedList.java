/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author WINDOWS 11
 */
public class LinkedList<T> {
    Node<T> head;
    Node<T> tail;
    int size;
    
    public LinkedList(){
        head = null;
        tail = null;
        size = 0;
    }
    
    public boolean isEmpty(){
        return (size == 0);
    }
    public int size(){
        return size;
    }
    //Tambah data baru (add last)
    public void add(T data){
        Node<T> node = new Node <>(data);
        if(isEmpty()){
            head = node;
            tail = node;
            
        }else{
            tail.next = node;
            tail = node;
        }
        size++;
    }
    
    //Cek mata kuliah prasyarat
    public boolean searchPrasyarat(T target){
        Node<T> current = head;
        while(current != null){
            if(current.data.equals(target)){
                return true;
            }
            current = current.next;
        }
        return false;
    }
}
