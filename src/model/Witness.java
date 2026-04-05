package model;

import java.util.Date;
import java.util.HashSet;
import java.util.Objects;

import Exceptions.FutureDateException;
import Exceptions.ObjectAlreadyExistsException;
import enums.Gender;

public class Witness extends Person{
	private HashSet<Testimony> testimoniesList;

	public Witness(int id, String firstName, String lastName, Date birthDate, String address, String phoneNumber,
			String email, Gender gender) throws FutureDateException {
		super(id, firstName, lastName, birthDate, address, phoneNumber, email, gender);
		this.testimoniesList = new HashSet<Testimony>();
	}
	
	
	public boolean addTestimony(Testimony testimony) throws ObjectAlreadyExistsException {
	    if(testimony == null)
	        throw new NullPointerException("Testimony cannot be null.");
	    if(testimoniesList.contains(testimony))
	        throw new ObjectAlreadyExistsException("This testimony already exists for the witness.");
	    testimoniesList.add(testimony);
	    return true;
	}


	
	public boolean removeTestimony(Testimony testimony) {
		if(testimony==null) return false;
		if(!testimoniesList.contains(testimony)) return false;
		testimoniesList.remove(testimony);
		return true;
	}

	public HashSet<Testimony> getTestimoniesList() {
		return testimoniesList;
	}

	public void setTestimoniesList(HashSet<Testimony> testimoniesList) {
		this.testimoniesList = testimoniesList;
	}

	@Override
	public String toString() {
		return "Witness [testimoniesList=" + testimoniesList + ", toString()=" + super.toString() + "]";
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result ;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Witness other = (Witness) obj;
		return Objects.equals(testimoniesList, other.testimoniesList);
	}

	
}
