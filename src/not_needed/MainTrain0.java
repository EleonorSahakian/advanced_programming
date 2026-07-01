package not_needed;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Date;
import java.util.Random;

import graph.TopicManagerSingleton.TopicManager;

public class MainTrain0 { // simple tests to get you going...
	
    public static void testMessage() {
        // Test String constructor
        String testString = "Hello";
        Message msgFromString = new Message(testString);
        if (!testString.equals(msgFromString.asText)) {
            System.out.println("Error: String constructor - asText does not match input string (-5)");
        }
        if (!java.util.Arrays.equals(testString.getBytes(), msgFromString.data)) {
            System.out.println("Error: String constructor - data does not match input string bytes (-5)");
        }
        if (!Double.isNaN(msgFromString.asDouble)) {
            System.out.println("Error: String constructor - asDouble should be NaN for non-numeric string (-5)");
        }
        if (msgFromString.date == null) {
            System.out.println("Error: String constructor - date should not be null (-5)");
        }
        
        // Test double constructor
        double testDouble = 10.2;
        Message msgFromDouble = new Message(testDouble);
        if (!(Double.toString(testDouble)).equals(msgFromDouble.asText)) {
            System.out.println(Double.toString(testDouble) + " != " + msgFromDouble.asText);
        }
        // Test date
        System.out.println("the date is " + msgFromDouble.date);
        
        // Test bytes constructor
        byte[] testBytes = "abcd".getBytes();
        Message msgFromBytes = new Message(testBytes);
        if (!("abcd").equals(msgFromBytes.asText)) {
            System.out.println("Error: Bytes constructor - asText does not match input string (-5)");
        }
        
    }    

    public static  abstract class AAgent implements Agent{
        public void reset() {}
        public void close() {}
        public String getName(){
            return getClass().getName();
        }
    }

    public static class TestAgent1 extends AAgent{

        double sum=0;
        int count=0;
        TopicManager tm=TopicManagerSingleton.get();

        public TestAgent1(){
            tm.getTopic("Numbers").subscribe(this);
        }

        @Override
        public void callback(String topic, Message msg) {
            count++;
            sum+=msg.asDouble;
            
            if(count%5==0){
                tm.getTopic("Sum").publish(new Message(sum));
                count=0;
            }
        }
    }

    public static class TestAgent2 extends AAgent{

        double sum=0;
        TopicManager tm=TopicManagerSingleton.get();

        public TestAgent2(){
            tm.getTopic("Sum").subscribe(this);
        }

        @Override
        public void callback(String topic, Message msg) {
            sum=msg.asDouble;
        }

        public double getSum(){
            return sum;
        }
        
    }

    public static void testAgents(){        
        TopicManager tm=TopicManagerSingleton.get();
        TestAgent1 a=new TestAgent1();
        TestAgent2 a2=new TestAgent2();        
        double sum=0;
        for(int c=0;c<3;c++){
            Topic num=tm.getTopic("Numbers");
            Random r=new Random();
            for(int i=0;i<5;i++){
                int x=r.nextInt(1000);
                num.publish(new Message(x));
                sum+=x;
            }
            double result=a2.getSum();
            if(result!=sum){
                System.out.println("your code published a wrong result (-10)");
            }
        }
        
        System.out.println("There are " + tm.getTopics().size() + " topics");
        /*
        System.out.println("There are " + tm.getTopic("Numbers").getSubsSize() + " subs in Numbers");
        tm.getTopic("Numbers").subscribe(a);
        System.out.println("Now there are " + tm.getTopic("Numbers").getSubsSize() + " (same) subs in Numbers");
        tm.getTopic("Numbers").unsubscribe(a);
        System.out.println("Now there are " + tm.getTopic("Numbers").getSubsSize() + " (-1) subs in Numbers");
        
        System.out.println("There are " + tm.getTopic("Numbers").getPubsSize() + " pubs in Numbers");
        tm.getTopic("Numbers").addPublisher(a);
        System.out.println("Now there are " + tm.getTopic("Numbers").getPubsSize() + " (+1) pubs in Numbers");
        tm.getTopic("Numbers").addPublisher(a);
        System.out.println("Now there are " + tm.getTopic("Numbers").getPubsSize() + " (same) pubs in Numbers");
        tm.getTopic("Numbers").removePublisher(a);
        System.out.println("Now there are " + tm.getTopic("Numbers").getPubsSize() + " (-1) pubs in Numbers");
        */
        
        tm.clear();
        System.out.println("After clear there are " + tm.getTopics().size() + " topics");
        
        a.close();
        a2.close();
    }

        
    public static void main(String[] args) {
        testMessage();
        testAgents();        
        System.out.println("done");
    }
}
