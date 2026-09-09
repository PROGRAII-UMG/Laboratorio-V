package org.realiquez.laboratorio_v_apis.entity;

public class Student {
    private Long id;
    private String nombre;
    private String apellido;
    private String carrera;
    private Integer edad;

    private Long courseId; // Relación con Course

    public Student(){}
    public Student(Long id, String nombre, String apellido, String carrera, Integer edad){
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.carrera = carrera;
        this.edad = edad;
    }

    //getters and setters

    public void setId(Long id){
        this.id = id;
    }

    public Long getId(){
        return this.id;
    }

    public void setNombre(String nombre){
        this.nombre = nombre;
    }

    public String getNombre(){
        return this.nombre;
    }

    public void setApellido(String apellido){
        this.apellido = apellido;
    }

    public String getApellido(){
        return this.apellido;
    }

    public void setCarrera(String carrera){
        this.carrera = carrera;
    }

    public String getCarrera(){
        return this.carrera;
    }

    public void setEdad(int edad){
        this.edad = edad;
    }

    public Integer getEdad(){
        return this.edad;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getCourseId() {
        return courseId;
    }
}
