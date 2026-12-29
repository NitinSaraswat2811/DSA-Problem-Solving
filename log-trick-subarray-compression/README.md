# 🚀 Log Trick (Subarray State Compression)

Ye folder **Log Trick** (ya **Subarray State Compression**) pattern ke problems aur Java solutions ke liye hai. Agar koi aisa sawal aaye jisme **saare contiguous subarrays** par `OR (|)`, `AND (&)`, `GCD`, ya `LCM` nikalna ho — toh ye pattern `O(N²)` ko seedha **`O(N log M)`** me tod deta hai!

---

## 🤔 1. Ye Pattern Kab Lagta Hai? (The Problem)

Maan lo tumhe ek array `nums` diya hai (size up to `10⁵`) aur sawaal puch raha hai:
- Kitne subarrays ka **GCD == k** hai?
- Kitne subarrays ka **LCM == k** hai?
- Saare subarrays ke **Bitwise OR / AND** kitne distinct values denge?

### Purane tarike kyun fail hote hain?
- **Brute Force (`O(N²)`):** Saare `N(N+1)/2` subarrays check karoge toh `N = 10⁵` par seedha **TLE** aa jayega.
- **Sliding Window:** Window shrink karte waqt `OR`, `AND`, `GCD`, ya `LCM` ko easily "undo" / remove nahi kar sakte (jaise sum me `sum -= nums[left]` kar dete hain, waisa yahan nahi hota).

---

## 💡 2. Asli Jugaad / Core Intuition

Socho tum right end `i` ko fix karke left ki taraf chal rahe ho (`i, i-1, i-2, ..., 0`).

In 4 monotonic operations ki ek khaas baat hoti hai — **ye lagataar change nahi hote**:
- **Bitwise OR (`|`):** Bits sirf `0 → 1` hoti hain (max ~30 baar change hoga).
- **Bitwise AND (`&`):** Bits sirf `1 → 0` hoti hain (max ~30 baar change hoga).
- **GCD:** Har baar jab GCD ghatta hai, wo kam se kam **aadha (`/2`)** ho jata hai (`log₂(10⁹) ≈ 30`).
- **LCM:** Har baar jab LCM badhta hai, wo kam se kam **double (`*2`)** ho jata hai (aur `> k` hote hi hum use chhod dete hain).

### Iska Matlab?
Index `i - 1` par khatam hone wale hazaron subarrays ke **alag-alag answers sirf ~30 hi ho sakte hain!**

Toh saare subarrays ko alag-alag yaad rakhne ke bajaye, hum unhe **compress** kar dete hain:
- `prev` me hum rakhte hain: **`{ value -> kitne subarrays is value par khatam hue }`**
- Jab naya element `nums[i]` aata hai, toh bas `prev` ke un ~30 values ke saath `nums[i]` ko combine karke ek naya `curr` bana lete hain.

---

## 🛠️ 3. Data Structure Kaise Chunein?

| Sawal kya maang raha hai? | Kya use karein? |
| :--- | :--- |
| **Distinct values** ya sirf check karna hai ki `k` exist karta hai ya nahi | `HashSet<Integer>` (ya fast performance ke liye `int[32]`) |
| **Count** of subarrays jinka result `== k` hai | `HashMap<Value, Frequency>` |

> **Notes ke liye best approach:** Hamesha **`HashMap<Value, Frequency>`** use karo. Interview aur revision ke time ye turant click karta hai, aur har variation pe same template fit baith'ta hai.

---

## 📝 4. Standard Java Template (`HashMap` Version)

```java
HashMap<Integer, Integer> prev = new HashMap<>();
int ans = 0;

for (int num : nums) {
    // Optional Pruning:
    // GCD ke liye: if (num % k != 0) { prev.clear(); continue; }
    // LCM ke liye: if (k % num != 0) { prev.clear(); continue; }

    HashMap<Integer, Integer> curr = new HashMap<>();
    curr.put(num, 1); // 1. Naya single-element subarray [num]

    // 2. Pichle saare compressed states ko 'num' se extend karo
    for (int preVal : prev.keySet()) {
        int newVal = operation(preVal, num); // GCD / LCM / OR / AND
        int count = prev.get(preVal);        // Purane state me kitne subarrays chhupe the

        // Sabhi 'count' subarrays ab naye 'newVal' me shift ho gaye!
        curr.put(newVal, curr.getOrDefault(newVal, 0) + count);
    }

    // 3. Answer update karo
    ans += curr.getOrDefault(k, 0);

    // 4. Roll forward
    prev = curr;
}
