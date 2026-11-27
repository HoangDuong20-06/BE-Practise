package vn.rikkei.cinemabox.showtime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
@Transactional
public class ShowTimeService {
    private final ShowtimeRepository showtimeRepository;

    public ShowTimeService(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }
    public ShowTimeResponse getById(Long id){
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu id=" + id));
        return ShowTimeResponse.from(showtime);
    }
}
