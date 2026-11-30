package entity;

import config.TownDemographics;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Represents a town that contains the population pools and schools.
 * The Town entity manages the overall population (students and staff) that can be
 * assigned to one or more schools. This allows for:
 * - Independent demographic configuration
 * - Population pools for mid-year enrollments, substitutes, rival schools
 * - Multiple schools sharing the same population pool
 */
public class Town implements Serializable {

    private static final long serialVersionUID = 1L;

    private String townName;
    private StudentPool studentPool;
    private StaffPool staffPool;
    private List<StandardSchool> schools;
    private final List<Neighborhood> neighborhoods;
    private final Map<String, Neighborhood> neighborhoodsByName;
    private TownDemographics demographics;
    private String[] townColors; // Colors that can be used for school spirit items
    private final Map<Student, CellPhone> studentPhones;
    private final Map<Staff, CellPhone> staffPhones;
    private final Set<String> usedPhoneNumbers;

    /**
     * Creates a new Town with empty pools and no schools.
     */
    public Town() {
        this.schools = new ArrayList<>();
        this.neighborhoods = new ArrayList<>();
        this.neighborhoodsByName = new HashMap<>();
        this.studentPool = new StudentPool();
        this.staffPool = new StaffPool();
        this.studentPhones = new LinkedHashMap<>();
        this.staffPhones = new LinkedHashMap<>();
        this.usedPhoneNumbers = new HashSet<>();
    }

    /**
     * Creates a new Town with the specified name.
     *
     * @param townName the name of the town
     */
    public Town(String townName) {
        this();
        this.townName = townName;
    }

    /**
     * Creates a new Town with the specified name and demographics.
     *
     * @param townName the name of the town
     * @param demographics the demographics configuration for population generation
     */
    public Town(String townName, TownDemographics demographics) {
        this(townName);
        this.demographics = demographics;
    }

    // ==================== Getters and Setters ====================

    public String getTownName() {
        return townName;
    }

    public void setTownName(String townName) {
        this.townName = townName;
    }

    public StudentPool getStudentPool() {
        return studentPool;
    }

    public void setStudentPool(StudentPool studentPool) {
        this.studentPool = studentPool;
    }

    public StaffPool getStaffPool() {
        return staffPool;
    }

    public void setStaffPool(StaffPool staffPool) {
        this.staffPool = staffPool;
    }

    public List<StandardSchool> getSchools() {
        return new ArrayList<>(schools);
    }

    public List<Neighborhood> getNeighborhoods() {
        return new ArrayList<>(neighborhoods);
    }

    public void setNeighborhoods(List<Neighborhood> neighborhoods) {
        clearNeighborhoods();
        if (neighborhoods == null) {
            return;
        }
        for (Neighborhood neighborhood : neighborhoods) {
            addNeighborhood(neighborhood);
        }
    }

    public void addNeighborhood(Neighborhood neighborhood) {
        if (neighborhood == null || neighborhood.getName() == null) {
            return;
        }
        neighborhoods.removeIf(existing -> neighborhood.getName().equals(existing.getName()));
        neighborhoods.add(neighborhood);
        neighborhoodsByName.put(neighborhood.getName(), neighborhood);
    }

    public void clearNeighborhoods() {
        neighborhoods.clear();
        neighborhoodsByName.clear();
    }

    public Neighborhood getNeighborhoodByName(String neighborhoodName) {
        return neighborhoodsByName.get(neighborhoodName);
    }

    public int getNeighborhoodCount() {
        return neighborhoods.size();
    }

    public TownDemographics getDemographics() {
        return demographics;
    }

    public void setDemographics(TownDemographics demographics) {
        this.demographics = demographics;
    }

    public String[] getTownColors() {
        return townColors != null ? townColors.clone() : null;
    }

    public void setTownColors(String[] townColors) {
        this.townColors = townColors != null ? townColors.clone() : null;
    }

    // ==================== School Management ====================

    /**
     * Adds a school to the town.
     *
     * @param school the school to add
     */
    public void addSchool(StandardSchool school) {
        if (school != null && !schools.contains(school)) {
            schools.add(school);
        }
    }

    /**
     * Removes a school from the town.
     *
     * @param school the school to remove
     * @return true if the school was removed, false otherwise
     */
    public boolean removeSchool(StandardSchool school) {
        return schools.remove(school);
    }

    /**
     * Gets a school by name.
     *
     * @param schoolName the name of the school
     * @return the school with the given name, or null if not found
     */
    public StandardSchool getSchoolByName(String schoolName) {
        for (StandardSchool school : schools) {
            if (school.getSchoolName().equals(schoolName)) {
                return school;
            }
        }
        return null;
    }

    /**
     * Gets the number of schools in the town.
     *
     * @return the number of schools
     */
    public int getSchoolCount() {
        return schools.size();
    }

    // ==================== Population Statistics ====================

    /**
     * Gets the total number of students in the town (assigned and unassigned).
     *
     * @return the total student population
     */
    public int getTotalStudentPopulation() {
        return studentPool.getTotalCount();
    }

    /**
     * Gets the total number of staff in the town (assigned and unassigned).
     *
     * @return the total staff population
     */
    public int getTotalStaffPopulation() {
        return staffPool.getTotalCount();
    }

    /**
     * Gets the number of unassigned students available for enrollment.
     *
     * @return the number of unassigned students
     */
    public int getAvailableStudentCount() {
        return studentPool.getUnassignedCount();
    }

    /**
     * Gets the number of unassigned staff available for hiring.
     *
     * @return the number of unassigned staff
     */
    public int getAvailableStaffCount() {
        return staffPool.getUnassignedCount();
    }

    // ==================== Convenience Methods ====================

    /**
     * Checks if the town has any schools.
     *
     * @return true if the town has at least one school
     */
    public boolean hasSchools() {
        return !schools.isEmpty();
    }

    /**
     * Checks if there are unassigned students available.
     *
     * @return true if there are unassigned students
     */
    public boolean hasAvailableStudents() {
        return studentPool.hasUnassigned();
    }

    /**
     * Checks if there are unassigned staff available.
     *
     * @return true if there are unassigned staff
     */
    public boolean hasAvailableStaff() {
        return staffPool.hasUnassigned();
    }

    // ==================== Cell Phone Management ====================

    /**
     * Assigns a cell phone to a student.
     *
     * @param student the student
     * @param phone   the cell phone to assign
     */
    public void assignStudentPhone(Student student, CellPhone phone) {
        studentPhones.put(student, phone);
        usedPhoneNumbers.add(phone.getPhoneNumber());
    }

    /**
     * Assigns a cell phone to a staff member.
     *
     * @param staff the staff member
     * @param phone the cell phone to assign
     */
    public void assignStaffPhone(Staff staff, CellPhone phone) {
        staffPhones.put(staff, phone);
        usedPhoneNumbers.add(phone.getPhoneNumber());
    }

    /**
     * Gets a student's cell phone.
     *
     * @param student the student
     * @return the cell phone, or null if the student doesn't have one
     */
    public CellPhone getStudentPhone(Student student) {
        return studentPhones.get(student);
    }

    /**
     * Gets a staff member's cell phone.
     *
     * @param staff the staff member
     * @return the cell phone, or null if the staff member doesn't have one
     */
    public CellPhone getStaffPhone(Staff staff) {
        return staffPhones.get(staff);
    }

    /**
     * Checks whether a student owns a cell phone.
     *
     * @param student the student
     * @return true if the student has a phone
     */
    public boolean hasPhone(Student student) {
        return studentPhones.containsKey(student);
    }

    /**
     * Checks whether a staff member owns a cell phone.
     *
     * @param staff the staff member
     * @return true if the staff member has a phone
     */
    public boolean hasPhone(Staff staff) {
        return staffPhones.containsKey(staff);
    }

    /**
     * Gets an unmodifiable view of all student phone assignments.
     *
     * @return map of students to their cell phones
     */
    public Map<Student, CellPhone> getAllStudentPhones() {
        return Collections.unmodifiableMap(studentPhones);
    }

    /**
     * Gets an unmodifiable view of all staff phone assignments.
     *
     * @return map of staff to their cell phones
     */
    public Map<Staff, CellPhone> getAllStaffPhones() {
        return Collections.unmodifiableMap(staffPhones);
    }

    /**
     * Gets the set of all phone numbers currently in use.
     *
     * @return unmodifiable set of assigned phone numbers
     */
    public Set<String> getUsedPhoneNumbers() {
        return Collections.unmodifiableSet(usedPhoneNumbers);
    }

    @Override
    public String toString() {
        return "Town{" +
                "name='" + townName + '\'' +
                ", schools=" + schools.size() +
                ", students=" + getTotalStudentPopulation() +
                ", staff=" + getTotalStaffPopulation() +
                '}';
    }
}
