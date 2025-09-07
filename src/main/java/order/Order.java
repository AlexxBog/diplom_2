package order;

import java.util.ArrayList;
import java.util.List;

public class Order {

    private String id;
    private String status;
    private String number;
    private String creationTime;
    private String updateTime;
    private List<String> ingredients;

    public Order(String id, String status, String number, String creationTime, String updateTime, List<String> ingredients) {
        this.id = id;
        this.status = status;
        this.number = number;
        this.creationTime = creationTime;
        this.updateTime = updateTime;
        this.ingredients = ingredients;
    }

    public Order() {
        ingredients = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getNumber() {
        return number;
    }

    public String getCreationTime() {
        return creationTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setCreationTime(String creationTime) {
        this.creationTime = creationTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }
}
