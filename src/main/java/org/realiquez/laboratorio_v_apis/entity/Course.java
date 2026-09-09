package org.realiquez.laboratorio_v_apis.entity;

public class Course {
    private Long id;
    private String nombre;
    private int cupos;

    public Course(){}
    public Course(Long id, String nombre, int cupos){
        this.id = id;
        this.nombre = nombre;
        this.cupos = cupos;
    }

    //getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCupos() {
        return cupos;
    }

    public void setCupos(int cupos) {
        this.cupos = cupos;
    }
    
}
