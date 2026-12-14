import java.util.Objects;


public class Product
{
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