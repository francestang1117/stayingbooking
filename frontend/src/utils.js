//const domain = "https://staybooking-24974689751.us-west1.run.app"; // domain for the backend
const domain = "http://localhost:8080";

export const login = async (credential) => {
  const loginUrl = `${domain}/auth/login`;
  // 1. send request
  // 返回的只是返回请求的状态
  const response = await fetch(loginUrl, {
    method: "POST",
    headers: {
      // backend 通过headers知道前端通过什么方法(这里json)压缩的body，这样后端就可以用同样的方法来拆解这个string(body)
      "Content-Type": "application/json",
    },
    body: JSON.stringify(credential),
  });
  // 2.deal with the response
  // 注册响应处理器
  if (response.status >= 300) {
    throw Error("Fail to log in");
  }
  return await response.json();
};

export const register = async (credential) => {
  const registerUrl = `${domain}/auth/register`;
  const response = await fetch(registerUrl, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(credential),
  });
  if (response.status >= 300) {
    throw Error("Fail to register");
  }
  // return await response.json();
};

export const getReservations = async () => {
  // get token from local storage (a storage for website to store info)
  const authToken = localStorage.getItem("authToken");
  const listReservationsUrl = `${domain}/bookings`;
  // get response
  // bearer is the type of token
  const response = await fetch(listReservationsUrl, {
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
  });
  if (response.status >= 300) {
    throw Error("Fail to get reservations list");
  }
  return await response.json();
};

// get info from the guests
export const searchStays = async (query) => {
  const authToken = localStorage.getItem("authToken");
  // since in the backend, we put these query in the request param,
  // 因为让我们手动写query(a=1&b=2)容易出错, 所以用URL
  // protocal(http/https)://domain:port/path?query parameter
  const searchStaysUrl = new URL(`${domain}/listings/search`);
  searchStaysUrl.searchParams.append("guest_number", query.guest_number);
  searchStaysUrl.searchParams.append(
    "checkin_date",
    query.checkin_date.format("YYYY-MM-DD"),
  );
  searchStaysUrl.searchParams.append(
    "checkout_date",
    query.checkout_date.format("YYYY-MM-DD"),
  );
  searchStaysUrl.searchParams.append("lat", 37);
  searchStaysUrl.searchParams.append("lon", -122);
  searchStaysUrl.searchParams.append("distance", 500000);

  const response = await fetch(searchStaysUrl, {
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
  });
  if (response.status >= 300) {
    throw Error("Fail to search stays");
  }
  return await response.json();
};

export const getStaysByHost = async () => {
  const authToken = localStorage.getItem("authToken");
  const listStaysUrl = `${domain}/listings`;

  const response = await fetch(listStaysUrl, {
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
  });
  if (response.status >= 300) {
    throw Error("Fail to get stay list");
  }
  return await response.json();
};

export const deleteStay = async (stayId) => {
  const authToken = localStorage.getItem("authToken");
  const deleteStayUrl = `${domain}/listings/${stayId}`;

  const response = await fetch(deleteStayUrl, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
  });
  if (response.status >= 300) {
    throw Error("Fail to delete stay");
  }
};

export const bookStay = async (data) => {
  const authToken = localStorage.getItem("authToken");
  const bookStayUrl = `${domain}/bookings`;

  const response = await fetch(bookStayUrl, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${authToken}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  });
  if (response.status >= 300) {
    throw Error("Fail to book reservation");
  }
};

export const cancelReservation = async (reservationId) => {
  const authToken = localStorage.getItem("authToken");
  const cancelReservationUrl = `${domain}/bookings/${reservationId}`;

  const response = await fetch(cancelReservationUrl, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
  });
  if (response.status >= 300) {
    throw Error("Fail to cancel reservation");
  }
};

export const getReservationsByStay = async (stayId) => {
  const authToken = localStorage.getItem("authToken");
  const getReservationsByStayUrl = `${domain}/listings/${stayId}/bookings`;

  const response = await fetch(getReservationsByStayUrl, {
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
  });
  if (response.status >= 300) {
    throw Error("Fail to get reservations by stay");
  }
  return await response.json();
};

export const uploadStay = async (data) => {
  const authToken = localStorage.getItem("authToken");
  const uploadStayUrl = `${domain}/listings`;

  const response = await fetch(uploadStayUrl, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${authToken}`,
    },
    body: data,
  });
  if (response.status >= 300) {
    throw Error("Fail to upload stay");
  }
};
