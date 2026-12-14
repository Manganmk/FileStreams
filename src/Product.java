import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.util.Objects;


public class Product implements Serializable
{
    public static final int ID_LENGTH = 6;
    public static final int NAME_LENGTH = 35;
    public static final int DESCRIPTION_LENGTH = 75;
    public static final int RECORD_SIZE = (ID_LENGTH + NAME_LENGTH + DESCRIPTION_LENGTH) * Character.BYTES + Double.BYTES;

    private String ID;
    private String name;
    private String description;
    private double cost;


    public Product(String ID, String name, String description, double cost)
    {
        this.ID = ID;
        this.name = name;
        this.description = description;
        setCost(cost);
    }


    public Product(String ID, String name, double cost)
    {
        this(ID, name, "", cost);
    }


    public String getID()
    {
        return ID;
    }


    public String getName()
    {
        return name;
    }


    public String getDescription()
    {
        return description;
    }


    public double getCost()
    {
        return cost;
    }


    public void setName(String name)
    {
        this.name = name;
    }


    public void setDescription(String description)
    {
        this.description = description;
    }


    public void setCost(double cost)
    {
        if (cost < 0)
        {
            throw new IllegalArgumentException("Cost cannot be negative: " + cost);
        }
        this.cost = cost;
    }


    public String getPaddedID()
    {
        return pad(ID, ID_LENGTH);
    }


    public String getPaddedName()
    {
        return pad(name, NAME_LENGTH);
    }


    public String getPaddedDescription()
    {
        return pad(description, DESCRIPTION_LENGTH);
    }


    public static String pad(String text, int length)
    {
        if (text.length() > length)
        {
            return text.substring(0, length);
        }
        return String.format("%-" + length + "s", text);
    }


    public void writeRandomRecord(RandomAccessFile file) throws IOException
    {
        file.writeChars(getPaddedID());
        file.writeChars(getPaddedName());
        file.writeChars(getPaddedDescription());
        file.writeDouble(cost);
    }


    public static Product readRandomRecord(RandomAccessFile file) throws IOException
    {
        String ID = readFixedString(file, ID_LENGTH);
        String name = readFixedString(file, NAME_LENGTH);
        String description = readFixedString(file, DESCRIPTION_LENGTH);
        double cost = file.readDouble();
        return new Product(ID, name, description, cost);
    }


    private static String readFixedString(RandomAccessFile file, int length) throws IOException
    {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++)
        {
            text.append(file.readChar());
        }
        return text.toString().trim();
    }


    public String toCSV()
    {
        return ID + "," + name + "," + description + "," + cost;
    }

    public String toJSON()
    {
        return "{"
                + "\"ID\":\"" + ID + "\","
                + "\"name\":\"" + name + "\","
                + "\"description\":\"" + description + "\","
                + "\"cost\":" + cost
                + "}";
    }

    public String toXML()
    {
        return "<Product>"
                + "<ID>" + ID + "</ID>"
                + "<name>" + name + "</name>"
                + "<description>" + description + "</description>"
                + "<cost>" + cost + "</cost>"
                + "</Product>";
    }

    @Override
    public String toString()
    {
        return "Product{" +
                "ID='" + ID + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", cost=" + cost +
                '}';
    }


    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Double.compare(cost, product.cost) == 0 &&
                Objects.equals(ID, product.ID) &&
                Objects.equals(name, product.name) &&
                Objects.equals(description, product.description);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(ID, name, description, cost);
    }
}
