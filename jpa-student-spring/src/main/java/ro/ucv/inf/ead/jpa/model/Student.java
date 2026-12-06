package ro.ucv.inf.ead.jpa.model;

import java.util.Set;
import java.util.HashSet;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "name", nullable = false, unique = true, length = 64)
	private String name;

	@Column(name = "faculty", nullable = false)
	private String faculty;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "addressId")
	private Address address;

	@OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<Phone> phones = new HashSet<>();

	@ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE})
	@JoinTable(
			name = "student_courses", 
			joinColumns = { @JoinColumn(name = "studentId", referencedColumnName = "id") }, 
			inverseJoinColumns = { @JoinColumn(name = "courseId", referencedColumnName = "id") }
	)
	private Set<Course> courses = new HashSet<>();

	public Student() {

	}

	public Student(String name, String faculty) {
		this.name = name;
		this.faculty = faculty;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getFaculty() {
		return faculty;
	}

	public void setFaculty(String faculty) {
		this.faculty = faculty;
	}

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public Set<Phone> getPhones() {
		return phones;
	}

	public void setPhones(Set<Phone> phones) {
		this.phones = phones;
	}

	public Set<Course> getCourses() {
		return courses;
	}

	public void setCourses(Set<Course> courses) {
		this.courses = courses;
	}
	
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("Student (");
		sb.append(id).append(", ");
		sb.append(name).append(", ");
		sb.append(faculty);
		if (getAddress() != null) {
			sb.append(", ").append(getAddress().toString());
		}
		sb.append(")");
		return sb.toString();
	}
	
//=========================================================================
 // Bidirectional Association Helper Methods
 // =========================================================================
 // In JPA, bidirectional relationships have two ends: an owning side (which
 // controls the foreign key / join table in the database) and an inverse side
 // (mappedBy). Hibernate does not automatically synchronize both sides in JVM
 // memory when one side is modified.
 //
 // Best Practice: Always use these helper methods instead of manipulating the
 // collections directly (e.g., avoid student.getCourses().add(course)) to
 // keep the in-memory object graph consistent and prevent subtle persistence bugs.

	/**
	 * Enrolls this student in the specified course and keeps both sides of the
	 * bidirectional {@code @ManyToMany} association synchronized in memory.
	 * <p>
	 * While JPA/Hibernate only checks the owning side ({@code Student.courses})
	 * when persisting changes to the database, updating {@code Course.students}
	 * ensures that the in-memory object graph remains consistent before a
	 * persistence context flush/clear occurs.
	 * </p>
	 *
	 * @param course the {@link Course} to associate with this student
	 */
	public void addCourse(Course course) {
	  if (course != null) {
	    this.courses.add(course);
	    course.getStudents().add(this);
	  }
	}

	/**
	 * Unenrolls this student from the specified course and keeps both sides of the
	 * bidirectional {@code @ManyToMany} association synchronized in memory.
	 * <p>
	 * Removing the reference from both collections prevents stale object references
	 * in the Persistence Context (first-level cache) and guarantees consistent
	 * behavior in unit tests and business logic.
	 * </p>
	 * 
	 * @param course the {@link Course} to disassociate from this student
	 */
	public void removeCourse(Course course) {
	  if (course != null) {
	    this.courses.remove(course);
	    course.getStudents().remove(this);
	  }
	}


	/**
	 * Associates a phone number with this student and synchronizes both sides of
	 * the bidirectional {@code @OneToMany} / {@code @ManyToOne} association.
	 * <p>
	 * In JPA, the {@code @ManyToOne} side ({@code Phone.student}) is typically the
	 * owning side that holds the foreign key column in the database. Setting both
	 * {@code this.phones} and {@code phone.setStudent(this)} guarantees that the
	 * foreign key is persisted properly and keeps the in-memory object graph
	 * consistent.
	 *
	 * @param phone the {@link Phone} to associate with this student
	 */
	public void addPhone(Phone phone) {
	  if (phone != null) {
	    this.phones.add(phone);
	    phone.setStudent(this);
	  }
	}

	/**
	 * Removes a phone number from this student and breaks the bidirectional
	 * {@code @OneToMany} / {@code @ManyToOne} association on both sides.
	 * <p>
	 * Setting {@code phone.setStudent(null)} detaches the child entity from its
	 * parent, which also triggers automatic deletion from the database if
	 * {@code orphanRemoval = true} is enabled on the {@code @OneToMany} mapping.
	 *
	 * @param phone the {@link Phone} to disassociate from this student
	 */
	public void removePhone(Phone phone) {
	  if (phone != null) {
	    this.phones.remove(phone);
	    phone.setStudent(null);
	  }
	}
}
