package practice.cache;


public class LLNode {
    private final String key;
    private Integer value;
    public LLNode next;
    public LLNode prev;

    public LLNode() {
        this.key = "Dummy";
        this.value = -1;
        next = prev = null;
    }

    public LLNode(String key, Integer value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "[key=" + key + ", value=" + value + "]";
    }

    public LLNode getNext() {
        return next;
    }

    public LLNode getPrev() {
        return prev;
    }

    
}
