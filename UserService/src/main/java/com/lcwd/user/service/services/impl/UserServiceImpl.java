package com.lcwd.user.service.services.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.lcwd.user.service.entities.Hotel;
import com.lcwd.user.service.entities.Rating;
import com.lcwd.user.service.entities.User;
import com.lcwd.user.service.exceptions.ResourceNotFoundException;
import com.lcwd.user.service.external.service.HotelService;
/*import com.lcwd.user.service.external.services.HotelService;*/
import com.lcwd.user.service.repositories.UserRepository;
import com.lcwd.user.service.services.UserService;

@Service
public class UserServiceImpl implements UserService {
	
	Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

	@Autowired
	private UserRepository userRepository;

	/*
	 * @Autowired private HotelService hotelService;
	 */

	@Autowired 
	private RestTemplate restTemplate;
	
	@Autowired
	private HotelService hotelService;

	@Override
	public User saveUser(User user) {
		String randomUserId = UUID.randomUUID().toString();
		user.setUserId(randomUserId);
		return userRepository.save(user);
	}

	@Override
	public List<User> getAllUser() {
		return userRepository.findAll();
	}

	@Override
	public User getUser(String userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User with given id is not found " + userId));
		
		Rating[] ratingsOfUser = restTemplate.getForObject("http://RATING-SERVICE/ratings/users/" + userId, Rating[].class);
		System.out.println(ratingsOfUser);
		logger.info("{}", ratingsOfUser);
		
		List<Rating> ratings = Arrays.stream(ratingsOfUser).toList();
		
		List<Rating> ratingList = ratings.stream().map(rating -> {
			//ResponseEntity<Hotel> forEntity = restTemplate.getForEntity("http://HOTEL-SERVICE/hotels/" + rating.getHotelId(), Hotel.class);
			//Hotel hotel = forEntity.getBody();
			Hotel hotel = hotelService.getHotel(rating.getHotelId());
			rating.setHotel(hotel);
			return rating;
		}).collect(Collectors.toList());
		
		user.setRatings(ratingList);
		return user;
	}

	/*
	 * @Override public User getUser(String userId) { User user =
	 * userRepository.findById(userId) .orElseThrow(() -> new
	 * ResourceNotFoundException("User with given id is not found " + userId));
	 * 
	 * Rating[] ratingsOfUser =
	 * restTemplate.getForObject("http://RATING-SERVICE/ratings/users/"+
	 * user.getUserId(), Rating[].class);
	 * 
	 * List<Rating> ratings = Arrays.asList(ratingsOfUser); logger.info("{} ",
	 * ratings);
	 * 
	 * for (Rating rating : ratings) { ResponseEntity<Hotel> forEntity =
	 * restTemplate
	 * .getForEntity("localhost:8082/hotels/8befca25-ee19-4b7b-91dd-9fd908f4429d",
	 * Hotel.class); logger.info("response status code", forEntity.getStatusCode());
	 * rating.setHotel(forEntity.getBody()); }
	 * 
	 * List<Rating> ratingsList = ratings.stream().map(rating -> {
	 * //ResponseEntity<Hotel> forEntity = restTemplate //
	 * .getForEntity("http://HOTEL-SERVICE/hotels/" + rating.getHotelId(),
	 * Hotel.class); Hotel hotel = hotelService.hotel(rating.getHotelId());
	 * //logger.info("response status code", forEntity.getStatusCode());
	 * rating.setHotel(hotel); return rating; }).collect(Collectors.toList());
	 * 
	 * user.setRatings(ratingsList); return user; }
	 */
	
	

}
