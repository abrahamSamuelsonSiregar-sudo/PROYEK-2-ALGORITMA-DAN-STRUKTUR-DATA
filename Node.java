/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author WINDOWS 11
 */
public class Node<T> {
    T data;
    Node<T> next;
    
    //constructor
    public Node(T data){
        this.data = data;
        this.next = null;
    }
}
