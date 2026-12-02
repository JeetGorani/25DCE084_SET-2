class itemunavailableexception extends Exception {
    public itemunavailableexception(String item) {
 super(item + " is not on the menu ...");
    }
    }
final class menu 
{    private menu(){
    }

    public static int price(String item) throws itemunavailableexception {
        switch(item) {
            case "Pizza":
                return 600;
            case "Pasta":
                return 550;
            case "Soup":
                return 350;
            default:
                throw new itemunavailableexception(item);
        }    }
}


class daysales{
    private int bills;
    private int total;

    public synchronized int issuebill(int amount) {
        bills = bills + 1;
        total = total + amount;
        return bills;
    }

    public synchronized int getbillcount() {
        return bills;
    }

    public synchronized int gettotal() {
        return total;
    }
}

abstract class counter implements Runnable {
     private String name;
      private String[] items;
     private daysales sales;
    private int bills;
     private int rejected;
     private int amount;

    public counter(String name,String[]items,daysales sales) {
        this.name=name;
        this.items= items ;
        this.sales =sales ;
    }
    public abstract int extracharge();
    public void run()
    {
        for (int i = 0; i < items.length; i++) {
            String item =items[i ] ;
            try {
                int price =menu.price(item) + extracharge();
                 Thread.sleep(50) ;
                int billno = sales.issuebill(price);
                bills=bills + 1;
                amount =amount+ price;

                System.out.println(String.format("b%02d ",billno) + "  " + name + "  " + item + "rs. " + price);
            } catch (itemunavailableexception e) {
                rejected = rejected + 1;
                System.out.println(name + " rejected: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public String getname() {
        return name;
    }

    public int getbills() {
        return bills;
    }

    public int getrejected() {
        return rejected;
    }

    public int getamount() {
        return amount;
    }
}

class dineincounter extends counter {
    public dineincounter(String[] items, daysales sales) {
        super("dine-in", items, sales);
    }

    public int extracharge() {
        return 20;
    }
}

class onlinecounter extends counter {
    public onlinecounter(String[] items, daysales sales) {
        super("online", items, sales);
    }

    public int extracharge() {
        return 40;
    }
}

public class main {
    public static void main(String[] args) {
        daysales sales = new daysales();

        String[] dineitems = {"Pizza", "Soup", "Sushi", "Pasta"};
        String[] onlineitems = {"Soup", "Pasta", "Burger", "Pizza"};

        counter[] counters = new counter[2];
         counters[0] = new dineincounter(dineitems, sales);
          counters[1] = new onlinecounter(onlineitems, sales);

    Thread[] threads = new Thread[2];
        for (int i = 0; i < counters.length; i++) {
             threads[i] = new Thread(counters[i], counters[i].getname());
    threads[i].start();
        }

        for (int i = 0; i < threads.length; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        int totalrejected = 0;
        System.out.println("-day summary-");
        for (int i = 0; i < counters.length; i++) {
            counter c = counters[i];
            totalrejected = totalrejected + c.getrejected();
            System.out.println(c.getname() + ": " + c.getbills() + " bill(s), " + c.getrejected() + " rejected, rs. " + c.getamount());
        }
    System.out.println("total bills  : " + sales.getbillcount());
         System.out.println("rejected  : " + totalrejected);
            System.out.println("day total  : rs. " + sales.gettotal());
    }
}