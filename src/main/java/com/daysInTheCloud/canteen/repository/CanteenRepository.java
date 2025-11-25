package com.daysInTheCloud.canteen.repository;

import com.daysInTheCloud.canteen.model.Canteen;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanteenRepository extends JpaRepository<Canteen, Long> {
}
