import apiClient from '@/services/api/client'

const MAX_IMAGE_SIZE = 5 * 1024 * 1024

const ALLOWED_IMAGE_TYPES = [
  'image/jpeg',
  'image/png'
]

const IMAGE_ID_PATTERN =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\.(jpg|png)$/

export const mediaApi = {

  validateImage(file) {

    if (!(file instanceof File)) {
      throw new Error('Please select an image')
    }

    if (file.size === 0) {
      throw new Error('The selected image is empty')
    }

    if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
      throw new Error('Only JPG and PNG images are supported')
    }

    if (file.size > MAX_IMAGE_SIZE) {
      throw new Error('Image size must not exceed 5 MB')
    }

    return true
  },

  async uploadImage(file) {

    this.validateImage(file)

    const formData = new FormData()

    formData.append('file', file)

    const result = await apiClient.post(
      '/media/upload',
      formData,
      {
        timeout: 60000
      }
    )

    if (
      !result?.id ||
      !IMAGE_ID_PATTERN.test(result.id)
    ) {
      throw new Error('Invalid media upload response')
    }

    return result
  },

  getImageUrl(imageId) {

    if (
      typeof imageId !== 'string' ||
      !IMAGE_ID_PATTERN.test(imageId)
    ) {
      return null
    }

    return `/api/media/${imageId}`
  }

}