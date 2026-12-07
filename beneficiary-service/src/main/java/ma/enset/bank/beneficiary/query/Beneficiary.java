package ma.enset.bank.beneficiary.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.bank.beneficiary.coreapi.PersonType;
import java.util.UUID;

@Entity
@Table(name = "beneficiaries")
public class Beneficiary {
    @Id private UUID id;
    private String name;
    private String firstName;
    private String rib;
    private String personType;
    protected Beneficiary() { }
    public Beneficiary(UUID id, String name, String firstName, String rib, PersonType personType) {
        this.id = id; this.name = name; this.firstName = firstName; this.rib = rib; this.personType = personType.name();
    }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getFirstName() { return firstName; }
    public String getRib() { return rib; }
    public PersonType getPersonType() { return PersonType.valueOf(personType); }
    public void update(String name, String firstName, String rib, PersonType type) { this.name=name; this.firstName=firstName; this.rib=rib; this.personType=type.name(); }
}
