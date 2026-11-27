package vn.rikkei.cinemabox.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Kiểm tra validate và xử lý lỗi của API tạo khách hàng. */
@SpringBootTest
@AutoConfigureMockMvc
class CustomerApiTest {

    private static final String URL = "/api/customers";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void thieuHoTenTraVe400VaKhongLuuDuLieu() throws Exception {
        long before = customerRepository.count();

        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"thieu.ten@example.com\",\"phone\":\"0901111111\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details[*].field", hasItem("fullName")));

        assertThat(customerRepository.count()).isEqualTo(before);
        assertThat(customerRepository.existsByEmail("thieu.ten@example.com")).isFalse();
    }

    @Test
    void emailSaiDinhDangTraVe400() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Nguyen Van Test\",\"email\":\"khong-phai-email\",\"phone\":\"0901111112\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details[*].field", hasItem("email")));
    }

    @Test
    void soDienThoaiSaiDinhDangTraVe400() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Nguyen Van Test\",\"email\":\"sdt.sai@example.com\",\"phone\":\"12345\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details[*].field", hasItem("phone")));
    }

    @Test
    void memberLevelSaiTraVe400() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Nguyen Van Test\",\"email\":\"level.sai@example.com\",\"phone\":\"0901111113\",\"memberLevel\":\"VIP\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details[*].field", hasItem("memberLevel")));
    }

    @Test
    void emailTrungTraVe409() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Nguyen Van Test\",\"email\":\"an.nguyen@example.com\",\"phone\":\"0901111114\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("CONFLICT"));
    }

    @Test
    void duLieuHopLeDuocLuuVaMemberLevelMacDinhLaStandard() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Nguyen Van Moi\",\"email\":\"moi.nguyen@example.com\",\"phone\":\"0901111115\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("moi.nguyen@example.com"))
                .andExpect(jsonPath("$.memberLevel").value("STANDARD"));

        assertThat(customerRepository.existsByEmail("moi.nguyen@example.com")).isTrue();
    }

    @Test
    void danhSachMacDinhPage0Size10() throws Exception {
        int total = (int) customerRepository.count();

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(total))
                .andExpect(jsonPath("$.content.length()").value(Math.min(10, total)));
    }

    @Test
    void danhSachSapXepTheoIdTangDan() throws Exception {
        mvc.perform(get(URL).param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[2].id").value(3));
    }

    @Test
    void phanTrangSize5TraVeDungTotalPages() throws Exception {
        int total = (int) customerRepository.count();

        mvc.perform(get(URL).param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(total))
                .andExpect(jsonPath("$.totalPages").value((int) Math.ceil(total / 5.0)))
                .andExpect(jsonPath("$.content.length()").value(Math.min(5, total)));
    }

    @Test
    void trangVuotQuaTraVe200VoiContentRong() throws Exception {
        int total = (int) customerRepository.count();
        int beyond = (int) Math.ceil(total / 10.0) + 3;

        mvc.perform(get(URL).param("page", String.valueOf(beyond)).param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(beyond))
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(total));
    }

    @Test
    void pageAmTraVe400() throws Exception {
        mvc.perform(get(URL).param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void sizeNgoaiKhoangTraVe400() throws Exception {
        mvc.perform(get(URL).param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));

        mvc.perform(get(URL).param("size", "51"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void thamSoKhongPhaiSoTraVe400() throws Exception {
        mvc.perform(get(URL).param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void bodyKhongPhaiJsonTraVe400() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }
}
