public class TestClass {
    
    public static void main(String[] args) {
        TestClass test = new TestClass();
        test.instanceMethod();
        staticMethod();
        
        if (args.length > 0) {
            System.out.println("Has arguments");
        } else {
            System.out.println("No arguments");
        }
        
        for (int i = 0; i < 10; i++) {
            System.out.println("Loop: " + i);
        }
    }
    
    public void instanceMethod() {
        System.out.println("Instance method called");
    }
    
    public static void staticMethod() {
        System.out.println("Static method called");
    }
}
