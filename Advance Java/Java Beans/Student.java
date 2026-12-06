import java.io.Serializable;

//1. class should be public and implements serializable interface(optional)
public class Student implements Serializable
{

  //2. Instance variable should be private
  private int id;
  private String name;
  private String address;

  //3. Should have default/no-args constructor
  public Student()
  {

  }

  //4. Create Getter and Setter methods
  public void setId(int id)
  {
    this.id=id;
  }

  public int getId()
  {
    return id;
  }

  public void setName(String name)
  {
    this.name=name;
  }
  public String getName()
  {
    return name;
  }

  public void setAddress(String address)
  {
    this.address=address;
  }
  public String getAddress()
  {
    return address;
  }
}