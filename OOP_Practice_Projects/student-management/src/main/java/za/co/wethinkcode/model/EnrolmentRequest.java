package za.co.wethinkcode.model;

public class EnrolmentRequest {
    private int requestId;
    private String studentName, studentId,moduleCode;
    private EnrolmentStatus status;

    public enum EnrolmentStatus{
        PENDING,IN_PROGRESS,COMPLETED, REJECTED
    }

    public String studentName(){return this.studentName;}

    public String studentId(){return this.studentId;}

    public String moduleCode(){return this.moduleCode;}

    public EnrolmentStatus status(){return this.status;}

    public void updateStatus(EnrolmentStatus newStatus){
        this.status = newStatus;
    }

    @Override
    public String toString(){
        return this.studentName + " "+
                this.studentId + " "+
                this.requestId + " " +
                this.status;
    }
}
