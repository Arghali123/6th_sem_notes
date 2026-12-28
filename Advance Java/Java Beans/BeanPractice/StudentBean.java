package BeanPractice;

import java.io.Serializable;

public class StudentBean implements Serializable{
  private static final long serialVersionUID=1L;

  private String name;
  private int age;
  private transient String temporaryToken;

  public StudentBean()
  {

  }

  public StudentBean(String name,int age,String temporaryToken)
  {
    this.name=name;
    this.age=age;
    this.temporaryToken=temporaryToken;
  }

      public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getTemporaryToken() {
        return temporaryToken;
    }

    public void setTemporaryToken(String temporaryToken) {
        this.temporaryToken = temporaryToken;
    }

    @Override
    public String toString() {
        return "StudentBean{name='" + name +
                "', age=" + age +
                ", temporaryToken='" + temporaryToken + "'}";
    }

}
