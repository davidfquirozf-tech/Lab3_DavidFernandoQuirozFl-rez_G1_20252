import java.util.*;
import java.util.function.*;

public class ListaEnlazada<T> implements Iterable<T> {
    private Nodo<T> head;
    private int size = 0;

    public ListaEnlazada() { head = null; size = 0; }

    public void add(T v) {
        Nodo<T> n = new Nodo<>(v);
        if (head == null) head = n;
        else {
            Nodo<T> cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = n;
        }
        size++;
    }

    public int size(){ return size; }

    public void forEachNode(Consumer<T> action){
        Nodo<T> cur = head;
        while (cur != null) {
            action.accept(cur.valor);
            cur = cur.next;
        }
    }

    public ListaEnlazada<T> filter(Predicate<T> pred){
        ListaEnlazada<T> res = new ListaEnlazada<>();
        Nodo<T> cur = head;
        while (cur != null) {
            if (pred.test(cur.valor)) res.add(cur.valor);
            cur = cur.next;
        }
        return res;
    }

    public <R> ListaEnlazada<R> map(Function<T, R> fn){
        ListaEnlazada<R> res = new ListaEnlazada<>();
        Nodo<T> cur = head;
        while (cur != null) {
            res.add(fn.apply(cur.valor));
            cur = cur.next;
        }
        return res;
    }

    public <R> R reduce(R identity, BiFunction<R, T, R> accumulator){
        R acc = identity;
        Nodo<T> cur = head;
        while (cur != null) {
            acc = accumulator.apply(acc, cur.valor);
            cur = cur.next;
        }
        return acc;
    }

    public java.util.List<T> toList(){
        java.util.List<T> out = new ArrayList<>();
        Nodo<T> cur = head;
        while (cur != null) {
            out.add(cur.valor);
            cur = cur.next;
        }
        return out;
    }

    @Override
    public java.util.Iterator<T> iterator() {
        return toList().iterator();
    }
}