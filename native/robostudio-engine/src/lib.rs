use serde::{Deserialize, Serialize};

#[derive(Clone, Debug, Serialize, Deserialize)]
pub struct Part {
    pub id: u64,
    pub name: String,
    pub position: [f32; 3],
    pub size: [f32; 3],
    pub anchored: bool,
}

#[derive(Clone, Debug, Default, Serialize, Deserialize)]
pub struct Scene {
    pub parts: Vec<Part>,
    next_id: u64,
}

impl Scene {
    pub fn new() -> Self {
        Self { parts: Vec::new(), next_id: 1 }
    }

    pub fn add_part(&mut self, name: &str, position: [f32; 3]) -> u64 {
        let id = self.next_id;
        self.next_id += 1;

        self.parts.push(Part {
            id,
            name: name.to_string(),
            position,
            size: [1.0, 1.0, 1.0],
            anchored: true,
        });
        id
    }

    pub fn remove_part(&mut self, id: u64) -> bool {
        let before = self.parts.len();
        self.parts.retain(|part| part.id != id);
        before != self.parts.len()
    }

    pub fn move_part(&mut self, id: u64, delta: [f32; 3]) -> bool {
        if let Some(part) = self.parts.iter_mut().find(|part| part.id == id) {
            for (position, change) in part.position.iter_mut().zip(delta) {
                *position += change;
            }
            true
        } else {
            false
        }
    }

    pub fn to_json(&self) -> Result<String, serde_json::Error> {
        serde_json::to_string_pretty(self)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn scene_add_move_remove() {
        let mut scene = Scene::new();
        let id = scene.add_part("Part", [0.0, 1.0, 0.0]);
        assert!(scene.move_part(id, [1.0, 0.0, 0.0]));
        assert_eq!(scene.parts[0].position[0], 1.0);
        assert!(scene.remove_part(id));
        assert!(scene.parts.is_empty());
    }
}
