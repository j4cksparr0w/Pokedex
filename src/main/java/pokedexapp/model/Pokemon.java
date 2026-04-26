package pokedexapp.model;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAccessType;

@XmlRootElement(name = "pokemon")
@XmlAccessorType(XmlAccessType.FIELD)

public class Pokemon {

    @XmlElement
    private int id;
    @XmlElement
    private String name;
    @XmlElement
    private String category;
    @XmlElement
    private boolean legendary;
    @XmlElement
    private String imagePath;
    @XmlElement
    private List<Integer> typeIds = new ArrayList<>();
    @XmlElement
    private List<Integer> weaknessIds = new ArrayList<>();
    @XmlElement
    private List<Integer> abilityIds = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isLegendary() {
        return legendary;
    }

    public void setLegendary(boolean legendary) {
        this.legendary = legendary;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public List<Integer> getTypeIds() {
        return typeIds;
    }

    public void setTypeIds(List<Integer> typeIds) {
        this.typeIds = typeIds;
    }

    public List<Integer> getWeaknessIds() {
        return weaknessIds;
    }

    public void setWeaknessIds(List<Integer> weaknessIds) {
        this.weaknessIds = weaknessIds;
    }

    public List<Integer> getAbilityIds() {
        return abilityIds;
    }

    public void setAbilityIds(List<Integer> abilityIds) {
        this.abilityIds = abilityIds;
    }

    public void addAbilityId(Integer abilityId) {
        this.abilityIds.add(abilityId);
    }

    public void addTypeId(Integer typeId) {
        this.typeIds.add(typeId);
    }

    public void addWeaknessId(Integer weaknessId) {
        this.weaknessIds.add(weaknessId);
    }
}
