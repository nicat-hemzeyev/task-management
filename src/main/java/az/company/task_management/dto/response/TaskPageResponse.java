package az.company.task_management.dto.response;
import java.util.List;

public record TaskPageResponse<T> (
     List<T> content,
     int pageNumber, //hansi sehife gosterilsin
     int pageSize, //nece- nece bolunsun
     long totalElements,  // umumi bolunmede nece dene element var
     int totalPages, //nece page var umumi
     boolean hasNext // novbeti sehife varmi?
){}
