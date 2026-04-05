package model;

import java.util.Date;
import java.util.HashSet;
import java.util.Objects;

import Exceptions.ObjectAlreadyExistsException;
import Exceptions.ObjectDoesNotExistException;
import enums.Specialization;
import enums.Status;

public abstract class Case {
    private static int count = 0;
    private String code;
    private Accused accused;
    private Date openedDate;
    private Status caseStatus;
    private Specialization caseType;
    private Lawyer lawyer;
    private HashSet<Meeting> meetingsList;
    private HashSet<Document> documentsList;
    private HashSet<Testimony> testimoniesList;
    private Verdict verdict;
        
    public Case(Accused accused, Date openedDate, Status caseStatus, Specialization caseType, Lawyer lawyer, Verdict verdict) {
        super();
        this.code = generateCode();
        count++;
        // Optionally validate that accused and openedDate are not null:
        if(accused == null) {
            throw new NullPointerException("Accused cannot be null.");
        }
        if(openedDate == null) {
            throw new NullPointerException("Opened date cannot be null.");
        }
        this.accused = accused;
        this.openedDate = openedDate;
        this.caseStatus = caseStatus;
        this.caseType = caseType;
        this.lawyer = lawyer;
        this.meetingsList = new HashSet<Meeting>();
        this.documentsList = new HashSet<Document>();
        this.testimoniesList = new HashSet<Testimony>();
        this.verdict = verdict;
    }
    
    public String generateCode() {
        if (this instanceof CriminalCase)
            return "c" + count;
        else if (this instanceof FamilyCase)
            return "m" + count;
        return "f" + count;
    }
    
    public Verdict getVerdict() {
        return verdict;
    }

    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
    }

    public boolean addMeeting(Meeting meeting) throws NullPointerException, ObjectAlreadyExistsException {
        if (meeting == null) {
            throw new NullPointerException("Meeting cannot be null.");
        }
        if (meetingsList.contains(meeting)) {
            throw new ObjectAlreadyExistsException("Meeting already exists in this case.");
        }
        meetingsList.add(meeting);
        return true;
    }
    
    public boolean removeMeeting(Meeting meeting) throws NullPointerException, ObjectDoesNotExistException {
        if (meeting == null) {
            throw new NullPointerException("Meeting cannot be null.");
        }
        if (!meetingsList.contains(meeting)) {
            throw new ObjectDoesNotExistException("Meeting does not exist in this case.");
        }
        meetingsList.remove(meeting);
        return true;
    }
    
    public boolean addDocument(Document doc) throws NullPointerException, ObjectAlreadyExistsException {
        if (doc == null) {
            throw new NullPointerException("Document cannot be null.");
        }
        if (documentsList.contains(doc)) {
            throw new ObjectAlreadyExistsException("Document already exists in this case.");
        }
        documentsList.add(doc);
        return true;
    }
    
    public boolean removeDocument(Document doc) throws NullPointerException, ObjectDoesNotExistException {
        if (doc == null) {
            throw new NullPointerException("Document cannot be null.");
        }
        if (!documentsList.contains(doc)) {
            throw new ObjectDoesNotExistException("Document does not exist in this case.");
        }
        documentsList.remove(doc);
        return true;
    }
    
    public boolean addTestimony(Testimony testimony) throws NullPointerException, ObjectAlreadyExistsException {
        if (testimony == null) {
            throw new NullPointerException("Testimony cannot be null.");
        }
        if (testimoniesList.contains(testimony)) {
            throw new ObjectAlreadyExistsException("Testimony already exists in this case.");
        }
        testimoniesList.add(testimony);
        return true;
    }
    
    public boolean removeTestimony(Testimony testimony) throws NullPointerException, ObjectDoesNotExistException {
        if (testimony == null) {
            throw new NullPointerException("Testimony cannot be null.");
        }
        if (!testimoniesList.contains(testimony)) {
            throw new ObjectDoesNotExistException("Testimony does not exist in this case.");
        }
        testimoniesList.remove(testimony);
        return true;
    }

    public static int getCount() {
        return count;
    }
    public static void setCount(int count) {
        Case.count = count;
    }

    public String getCode() {
        return code;
    }

    public Accused getAccused() {
        return accused;
    }

    public void setAccused(Accused accused) {
        this.accused = accused;
    }

    public Date getOpenedDate() {
        return openedDate;
    }

    public void setOpenedDate(Date openedDate) {
        this.openedDate = openedDate;
    }
    
    public Status getCaseStatus() {
        return caseStatus;
    }

    public void setCaseStatus(Status caseStatus) {
        this.caseStatus = caseStatus;
    }

    public Specialization getCaseType() {
        return caseType;
    }

    public void setCaseType(Specialization caseType) {
        this.caseType = caseType;
    }

    public Lawyer getLawyer() {
        return lawyer;
    }
    public void setLawyer(Lawyer lawyer) {
        this.lawyer = lawyer;
    }
    public HashSet<Meeting> getMeetingsList() {
        return meetingsList;
    }
    public void setMeetingsList(HashSet<Meeting> meetingsList) {
        this.meetingsList = meetingsList;
    }
    public HashSet<Document> getDocumentsList() {
        return documentsList;
    }

    public void setDocumentsList(HashSet<Document> documentsList) {
        this.documentsList = documentsList;
    }

    public HashSet<Testimony> gettestimoniesList() {
        return testimoniesList;
    }

    public void settestimoniesList(HashSet<Testimony> testimoniesList) {
        this.testimoniesList = testimoniesList;
    }

    @Override
    public String toString() {
        return "Case [code=" + code + ", accused=" + accused + ", openedDate=" + openedDate + ", caseStatus="
                + caseStatus + ", caseType=" + caseType + ", lawyer=" + lawyer.getFirstName() + "]";
    }

    @Override
    public int hashCode() {
        // Use only immutable and unique fields
        return Objects.hash(code, caseStatus, caseType);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Case other = (Case) obj;
        return Objects.equals(accused, other.accused) && caseStatus == other.caseStatus && caseType == other.caseType
                && Objects.equals(code, other.code) && Objects.equals(documentsList, other.documentsList)
                && Objects.equals(lawyer, other.lawyer) && Objects.equals(meetingsList, other.meetingsList)
                && Objects.equals(openedDate, other.openedDate)
                && Objects.equals(testimoniesList, other.testimoniesList) && Objects.equals(verdict, other.verdict);
    }   

    public abstract void describeSpecialProperties();

}
