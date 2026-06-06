package za.co.wethinkcode.model;

public class Module{
    private String code;
    private String name;
    private int credits;

    public Module(String code, String name,int credits){
        this.code = code;
        this.name= name;
        this.credits= credits;
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public int credits() {
        return credits;
    }

    public void updateCredits(int newCredits){
        if(newCredits<=0) throw new IllegalArgumentException();
        this.credits += newCredits;
    }

    @Override
    public String toString() {
        return "Module{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", credits=" + credits +
                '}';
    }
}