public class Nodo<T> {
    public T valor;
    public Nodo<T> next;
    public Nodo(T v) { valor = v; next = null; }
}